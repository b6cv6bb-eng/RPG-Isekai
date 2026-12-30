package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameAudioManager
import com.example.data.model.ProtagonistDraft
import com.example.data.repository.SaveRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

class TestWorldViewModel(
    private val saveSlotId: Long,
    private val saveRepository: SaveRepository,
    private val audioManager: GameAudioManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(TestWorldUiState())
    val uiState: StateFlow<TestWorldUiState> = _uiState.asStateFlow()

    private var joystickX: Float = 0f
    private var joystickY: Float = 0f
    private var nextEntityId: Long = 1L
    private var mpRegenAccumulator: Float = 0f
    private var typewriterAccumulator: Float = 0f
    private var statusHintTimer: Float = 0f

    init {
        viewModelScope.launch {
            val loaded = if (saveSlotId > 0L) {
                saveRepository.getSaveSlotById(saveSlotId)?.protagonist
            } else {
                saveRepository.savedGames.firstOrNull()?.firstOrNull()?.protagonist
            }
            if (loaded != null) {
                _uiState.update { it.copy(protagonist = loaded) }
            }
        }
    }

    fun setJoystickInput(dx: Float, dy: Float) {
        val mag = sqrt(dx * dx + dy * dy)
        if (mag > 1f) {
            joystickX = dx / mag
            joystickY = dy / mag
        } else {
            joystickX = dx
            joystickY = dy
        }
    }

    fun stepSimulation(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0f, 0.05f)
        _uiState.update { state ->
            // Pause world movement while in dialogue, only animate typewriter & particles
            if (state.activeDialogue != null) {
                val dlg = state.activeDialogue
                val updatedDialogue = if (!dlg.isTextComplete) {
                    typewriterAccumulator += dt * 60f
                    val addChars = typewriterAccumulator.toInt()
                    if (addChars > 0) {
                        typewriterAccumulator -= addChars
                        val nextCount = (dlg.visibleChars + addChars).coerceAtMost(dlg.node.text.length)
                        dlg.copy(
                            visibleChars = nextCount,
                            isTextComplete = nextCount >= dlg.node.text.length
                        )
                    } else {
                        dlg
                    }
                } else {
                    dlg
                }
                return@update state.copy(
                    isMoving = false,
                    activeDialogue = updatedDialogue
                )
            }

            // 1. Movement & Collision
            val moveSpeed = 215f
            val deadzone = 0.12f
            val mag = sqrt(joystickX * joystickX + joystickY * joystickY)
            var px = state.playerX
            var py = state.playerY
            var facing = state.facing
            var moving = false
            var walkCycle = state.walkCycle

            if (mag > deadzone) {
                moving = true
                px += joystickX * moveSpeed * dt
                py += joystickY * moveSpeed * dt
                walkCycle = (walkCycle + dt * 11.5f * mag.coerceAtLeast(0.45f)) % (2f * PI.toFloat())

                facing = when {
                    abs(joystickX) > abs(joystickY) -> {
                        if (joystickX < 0f) FacingDirection.LEFT else FacingDirection.RIGHT
                    }
                    joystickY < 0f -> FacingDirection.UP
                    else -> FacingDirection.DOWN
                }

                // World boundaries (inside lush meadow clearing)
                px = px.coerceIn(135f, state.worldWidth - 135f)
                py = py.coerceIn(160f, state.worldHeight - 120f)

                // Circle collision against tree trunks, NPC, dummy, signpost
                val playerRadius = 20f
                state.trees.forEach { tree ->
                    val dx = px - tree.x
                    val dy = py - tree.y
                    val minDist = playerRadius + tree.trunkRadius
                    val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
                    if (dist < minDist) {
                        px = tree.x + (dx / dist) * minDist
                        py = tree.y + (dy / dist) * minDist
                    }
                }

                // Solid gentle push-out for NPC, dummy, signpost, and solid meadow props
                val obstacles = buildList {
                    add(Triple(state.npcX, state.npcY, 22f))
                    add(Triple(state.dummyX, state.dummyY, 24f))
                    add(Triple(state.signX, state.signY, 20f))
                    state.props.filter { it.solidRadius > 0f }.forEach {
                        add(Triple(it.x, it.y, it.solidRadius))
                    }
                }
                obstacles.forEach { (ox, oy, rad) ->
                    val dx = px - ox
                    val dy = py - oy
                    val minDist = playerRadius + rad
                    val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
                    if (dist < minDist) {
                        px = ox + (dx / dist) * minDist
                        py = oy + (dy / dist) * minDist
                    }
                }
            } else {
                walkCycle = 0f
            }

            // 2. Cooldowns & MP Regen
            val nextAttackAnim = (state.attackAnimSec - dt).coerceAtLeast(0f)
            val nextAttackCd = (state.attackCooldownSec - dt).coerceAtLeast(0f)
            val nextCastAnim = (state.castAnimSec - dt).coerceAtLeast(0f)
            val nextMagicCd = (state.magicCooldownSec - dt).coerceAtLeast(0f)
            val nextDummyFlash = (state.dummyHitFlashSec - dt).coerceAtLeast(0f)

            var nextMp = state.mp
            if (state.hasMagic && nextMp < state.maxMp) {
                mpRegenAccumulator += dt * 4.5f
                val gain = mpRegenAccumulator.toInt()
                if (gain > 0) {
                    mpRegenAccumulator -= gain
                    nextMp = (nextMp + gain).coerceAtMost(state.maxMp)
                }
            }

            // 3. Projectiles & Dummy Hit Detection
            val updatedProjectiles = mutableListOf<MagicProjectile>()
            val newBursts = mutableListOf<MagicImpactBurst>()
            val newNumbers = mutableListOf<FloatingNumber>()
            var dummyFlashOut = nextDummyFlash

            state.projectiles.forEach { proj ->
                val nx = proj.x + proj.vx * dt
                val ny = proj.y + proj.vy * dt
                val nAge = proj.ageSec + dt

                val hitDummy = hypot(nx - state.dummyX, ny - state.dummyY) <= 36f
                val hitTree = state.trees.any { hypot(nx - it.x, ny - it.y) <= it.trunkRadius + 10f }
                val outOfBounds = nx < 60f || nx > state.worldWidth - 60f || ny < 60f || ny > state.worldHeight - 60f

                if (hitDummy) {
                    dummyFlashOut = 0.28f
                    newBursts += MagicImpactBurst(id = nextEntityId++, x = nx, y = ny, isMagic = true)
                    newNumbers += FloatingNumber(
                        id = nextEntityId++,
                        x = state.dummyX,
                        y = state.dummyY - 52f,
                        text = "-34 ✨",
                        isMagic = true
                    )
                } else if (hitTree || outOfBounds) {
                    newBursts += MagicImpactBurst(id = nextEntityId++, x = nx, y = ny, isMagic = true)
                } else if (nAge < proj.maxLifeSec) {
                    updatedProjectiles += proj.copy(x = nx, y = ny, ageSec = nAge)
                }
            }

            val updatedBursts = (state.bursts + newBursts)
                .map { it.copy(ageSec = it.ageSec + dt) }
                .filter { it.ageSec < 0.45f }

            val updatedNumbers = (state.floatingNumbers + newNumbers)
                .map { it.copy(y = it.y - dt * 36f, ageSec = it.ageSec + dt) }
                .filter { it.ageSec < 0.95f }

            // 4. Proximity check for Action (Wildcard) button
            val distNpc = hypot(px - state.npcX, py - state.npcY)
            val distDummy = hypot(px - state.dummyX, py - state.dummyY)
            val distSign = hypot(px - state.signX, py - state.signY)

            val nearby = when {
                distNpc <= 95f -> InteractableType.NPC_SELENE
                distSign <= 85f -> InteractableType.SIGNPOST
                distDummy <= 85f -> InteractableType.TRAINING_DUMMY
                else -> null
            }

            // NPC turns to face player when nearby
            val npcFace = if (distNpc <= 130f) {
                if (px < state.npcX) FacingDirection.LEFT else FacingDirection.RIGHT
            } else {
                FacingDirection.DOWN
            }

            val nextHint = if (statusHintTimer > 0f) {
                statusHintTimer = (statusHintTimer - dt).coerceAtLeast(0f)
                if (statusHintTimer == 0f) null else state.statusHint
            } else {
                null
            }

            state.copy(
                playerX = px,
                playerY = py,
                facing = facing,
                isMoving = moving,
                walkCycle = walkCycle,
                mp = nextMp,
                attackAnimSec = nextAttackAnim,
                attackCooldownSec = nextAttackCd,
                castAnimSec = nextCastAnim,
                magicCooldownSec = nextMagicCd,
                npcFacing = npcFace,
                dummyHitFlashSec = dummyFlashOut,
                projectiles = updatedProjectiles,
                bursts = updatedBursts,
                floatingNumbers = updatedNumbers,
                nearbyInteractable = nearby,
                statusHint = nextHint
            )
        }
    }

    fun triggerMeleeAttack() {
        val state = _uiState.value
        if (state.activeDialogue != null || state.attackCooldownSec > 0f) return

        audioManager.playSwordSlash()
        val dirVec = directionVector(state.facing)
        val slashX = state.playerX + dirVec.first * 48f
        val slashY = state.playerY + dirVec.second * 48f

        val hitDummy = hypot(slashX - state.dummyX, slashY - state.dummyY) <= 56f ||
            hypot(state.playerX - state.dummyX, state.playerY - state.dummyY) <= 72f

        _uiState.update { current ->
            val extraBursts = if (hitDummy) {
                listOf(MagicImpactBurst(id = nextEntityId++, x = current.dummyX, y = current.dummyY - 12f, isMagic = false))
            } else emptyList()
            val extraNums = if (hitDummy) {
                listOf(FloatingNumber(id = nextEntityId++, x = current.dummyX, y = current.dummyY - 48f, text = "-18 ⚔", isMagic = false))
            } else emptyList()

            current.copy(
                attackAnimSec = 0.28f,
                attackCooldownSec = 0.36f,
                dummyHitFlashSec = if (hitDummy) 0.24f else current.dummyHitFlashSec,
                bursts = current.bursts + extraBursts,
                floatingNumbers = current.floatingNumbers + extraNums
            )
        }
    }

    fun triggerMagicCast() {
        val state = _uiState.value
        if (state.activeDialogue != null || !state.hasMagic || state.magicCooldownSec > 0f) return

        val mpCost = 12
        if (state.mp < mpCost) {
            statusHintTimer = 1.8f
            _uiState.update { it.copy(statusHint = "Mana insuficiente! Aguarde recarregar.") }
            return
        }

        audioManager.playMagicCast()
        val dirVec = directionVector(state.facing)
        val speed = 430f
        val spawnX = state.playerX + dirVec.first * 26f
        val spawnY = state.playerY + dirVec.second * 26f - 8f

        val orb = MagicProjectile(
            id = nextEntityId++,
            x = spawnX,
            y = spawnY,
            vx = dirVec.first * speed,
            vy = dirVec.second * speed
        )

        _uiState.update { current ->
            current.copy(
                mp = (current.mp - mpCost).coerceAtLeast(0),
                castAnimSec = 0.40f,
                magicCooldownSec = 0.50f,
                projectiles = current.projectiles + orb
            )
        }
    }

    fun triggerWildcardAction() {
        val state = _uiState.value
        if (state.activeDialogue != null) {
            advanceDialogueByTap()
            return
        }

        when (state.nearbyInteractable) {
            InteractableType.NPC_SELENE -> {
                audioManager.playUiClick(isConfirm = true)
                startDialogueNode("selene_intro", state.protagonist)
            }
            InteractableType.SIGNPOST -> {
                audioManager.playUiClick()
                startDialogueNode("signpost_read", state.protagonist)
            }
            InteractableType.TRAINING_DUMMY -> {
                audioManager.playUiClick()
                startDialogueNode("dummy_inspect", state.protagonist)
            }
            null -> {
                statusHintTimer = 1.8f
                _uiState.update {
                    it.copy(statusHint = "Aproxime-se de Selene, da placa ou do boneco para usar Ação.")
                }
            }
        }
    }

    fun advanceDialogueByTap() {
        val state = _uiState.value
        val active = state.activeDialogue ?: return

        if (!active.isTextComplete) {
            _uiState.update {
                it.copy(
                    activeDialogue = active.copy(
                        visibleChars = active.node.text.length,
                        isTextComplete = true
                    )
                )
            }
            return
        }

        // Wait for player to pick a choice if choices are present
        if (active.node.choices.isNotEmpty()) return

        audioManager.playDialogueAdvance()
        val nextId = active.node.nextNodeId
        if (nextId == null) {
            _uiState.update { it.copy(activeDialogue = null) }
        } else {
            startDialogueNode(nextId, state.protagonist)
        }
    }

    fun selectDialogueChoice(choice: DialogueChoice) {
        audioManager.playUiClick(isConfirm = true)
        // Build protagonist spoken node showing the player's detailed portrait and exact spoken line!
        val spokenNode = DialogueNode(
            id = "protagonist_spoken_${choice.id}",
            speaker = DialogueSpeaker.PROTAGONIST,
            expression = choice.protagonistExpression,
            text = choice.spokenText,
            nextNodeId = choice.nextNodeId
        )
        typewriterAccumulator = 0f
        _uiState.update {
            it.copy(
                activeDialogue = ActiveDialogueState(
                    node = spokenNode,
                    visibleChars = 0,
                    isTextComplete = false
                )
            )
        }
    }

    fun closeDialogue() {
        _uiState.update { it.copy(activeDialogue = null) }
    }

    private fun startDialogueNode(nodeId: String, protagonist: ProtagonistDraft) {
        val node = buildDialogueNode(nodeId, protagonist)
        typewriterAccumulator = 0f
        if (node == null) {
            _uiState.update { it.copy(activeDialogue = null) }
        } else {
            _uiState.update {
                it.copy(
                    activeDialogue = ActiveDialogueState(
                        node = node,
                        visibleChars = 0,
                        isTextComplete = false
                    )
                )
            }
        }
    }

    private fun buildDialogueNode(nodeId: String, protagonist: ProtagonistDraft): DialogueNode? {
        val heroName = protagonist.firstName.ifBlank { "Viajante" }
        return when (nodeId) {
            "selene_intro" -> DialogueNode(
                id = "selene_intro",
                speaker = DialogueSpeaker.NPC_SELENE,
                expression = DialogueExpression.SURPRISED,
                text = "Ora! Essa aura dourada ao redor de você... Não me diga que acabou de atravessar o Véu Astral, $heroName?",
                nextNodeId = "selene_greeting_prompt"
            )
            "selene_greeting_prompt" -> DialogueNode(
                id = "selene_greeting_prompt",
                speaker = DialogueSpeaker.NPC_SELENE,
                expression = DialogueExpression.HAPPY,
                text = "Bem-vindo à Clareira de Eldoria! Eu sou Selene Veyra, batedora da guilda. Como você está se sentindo após a travessia?",
                choices = listOf(
                    DialogueChoice(
                        id = "confident",
                        label = "Confiante e pronto para testar minhas habilidades",
                        spokenText = "Estou ótimo, Selene! Já consigo sentir a lâmina e até um fluxo de magia astral nas minhas mãos.",
                        protagonistExpression = DialogueExpression.DETERMINED,
                        nextNodeId = "selene_react_confident"
                    ),
                    DialogueChoice(
                        id = "curious",
                        label = "Maravilhado com este mundo novo",
                        spokenText = "Esse lugar parece saído de um sonho... O céu, a brisa nessa grama... É mesmo outro mundo?",
                        protagonistExpression = DialogueExpression.CURIOUS,
                        nextNodeId = "selene_react_curious"
                    ),
                    DialogueChoice(
                        id = "cautious",
                        label = "Cauteloso, analisando meus arredores",
                        spokenText = "Ainda estou absorvendo tudo com calma. Por que me observava tão atenta perto dessas árvores?",
                        protagonistExpression = DialogueExpression.NEUTRAL,
                        nextNodeId = "selene_react_cautious"
                    )
                )
            )
            "selene_react_confident" -> DialogueNode(
                id = "selene_react_confident",
                speaker = DialogueSpeaker.NPC_SELENE,
                expression = DialogueExpression.HAPPY,
                text = "Hmpf, gostei do espírito! Já que despertou com mana ativa, experimente acertar o Boneco de Treino ali à direita com sua espada ou com uma orbe mágica!",
                nextNodeId = "selene_followup_question"
            )
            "selene_react_curious" -> DialogueNode(
                id = "selene_react_curious",
                speaker = DialogueSpeaker.NPC_SELENE,
                expression = DialogueExpression.SHY,
                text = "H-hum! Sim, aqui é Eldoria... E não fique olhando tão encantado assim! Mas admito que essa clareira fica linda quando as partículas astrais brilham.",
                nextNodeId = "selene_followup_question"
            )
            "selene_react_cautious" -> DialogueNode(
                id = "selene_react_cautious",
                speaker = DialogueSpeaker.NPC_SELENE,
                expression = DialogueExpression.CURIOUS,
                text = "Prudência mantém qualquer aventureiro vivo! Notei o brilho de invocação quando você apareceu aqui — e vi logo que carrega magia consigo.",
                nextNodeId = "selene_followup_question"
            )
            "selene_followup_question" -> DialogueNode(
                id = "selene_followup_question",
                speaker = DialogueSpeaker.NPC_SELENE,
                expression = DialogueExpression.HAPPY,
                text = "Quer saber mais sobre o combate aqui na clareira ou prefere explorar livremente agora?",
                choices = listOf(
                    DialogueChoice(
                        id = "ask_magic",
                        label = "Perguntar como funciona a Magia e o Ataque",
                        spokenText = "Me explica rapidinho como funcionam os golpes de espada e a magia que liberei neste modo de teste.",
                        protagonistExpression = DialogueExpression.CURIOUS,
                        nextNodeId = "selene_explain_combat"
                    ),
                    DialogueChoice(
                        id = "go_explore",
                        label = "Agradecer e ir testar os movimentos",
                        spokenText = "Obrigado pelas dicas, Selene! Vou dar uma volta pela clareira e treinar no boneco ali.",
                        protagonistExpression = DialogueExpression.HAPPY,
                        nextNodeId = "selene_farewell"
                    )
                )
            )
            "selene_explain_combat" -> DialogueNode(
                id = "selene_explain_combat",
                speaker = DialogueSpeaker.NPC_SELENE,
                expression = DialogueExpression.DETERMINED,
                text = "O golpe de espada acerta inimigos ou alvos à sua frente na hora. Já o botão de Magia dispara um projétil astral usando sua barra azul de Mana — que recarrega sozinha aos poucos!",
                nextNodeId = "selene_farewell"
            )
            "selene_farewell" -> DialogueNode(
                id = "selene_farewell",
                speaker = DialogueSpeaker.NPC_SELENE,
                expression = DialogueExpression.HAPPY,
                text = "Estarei bem aqui se quiser conversar de novo, $heroName. Boa sorte no treino!",
                nextNodeId = null
            )
            "signpost_read" -> DialogueNode(
                id = "signpost_read",
                speaker = DialogueSpeaker.NARRATOR,
                expression = DialogueExpression.NEUTRAL,
                text = "Placa de Madeira Antiga: «Clareira Leste de Eldoria — Área de Treinamento Livre. Fale com Selene Veyra e teste sua lâmina no Boneco de Palha.»",
                nextNodeId = null
            )
            "dummy_inspect" -> DialogueNode(
                id = "dummy_inspect",
                speaker = DialogueSpeaker.PROTAGONIST,
                expression = DialogueExpression.DETERMINED,
                text = "Um boneco de treino reforçado com runas. Perfeito para testar o alcance da minha espada e da minha magia astral!",
                nextNodeId = null
            )
            else -> null
        }
    }

    private fun directionVector(facing: FacingDirection): Pair<Float, Float> = when (facing) {
        FacingDirection.DOWN -> 0f to 1f
        FacingDirection.UP -> 0f to -1f
        FacingDirection.LEFT -> -1f to 0f
        FacingDirection.RIGHT -> 1f to 0f
    }
}
