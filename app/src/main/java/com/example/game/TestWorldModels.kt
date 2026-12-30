package com.example.game

import com.example.data.model.ProtagonistDraft

enum class FacingDirection {
    DOWN,
    UP,
    LEFT,
    RIGHT
}

enum class DialogueSpeaker {
    NPC_SELENE,
    PROTAGONIST,
    NARRATOR
}

enum class DialogueExpression {
    NEUTRAL,
    HAPPY,
    CURIOUS,
    SURPRISED,
    DETERMINED,
    SHY
}

data class DialogueChoice(
    val id: String,
    val label: String,
    val spokenText: String,
    val protagonistExpression: DialogueExpression,
    val nextNodeId: String
)

data class DialogueNode(
    val id: String,
    val speaker: DialogueSpeaker,
    val expression: DialogueExpression,
    val text: String,
    val choices: List<DialogueChoice> = emptyList(),
    val nextNodeId: String? = null
)

enum class InteractableType(val actionLabel: String) {
    NPC_SELENE("Conversar"),
    TRAINING_DUMMY("Inspecionar"),
    SIGNPOST("Ler Placa")
}

data class WorldTree(
    val id: String,
    val x: Float,
    val y: Float,
    val scale: Float,
    val trunkRadius: Float = 26f,
    val variant: Int = 0
)

data class Wildflower(
    val x: Float,
    val y: Float,
    val colorType: Int,
    val size: Float,
    val phaseOffset: Float
)

data class MagicProjectile(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val ageSec: Float = 0f,
    val maxLifeSec: Float = 1.15f
)

data class MagicImpactBurst(
    val id: Long,
    val x: Float,
    val y: Float,
    val ageSec: Float = 0f,
    val isMagic: Boolean = true
)

data class FloatingNumber(
    val id: Long,
    val x: Float,
    val y: Float,
    val text: String,
    val isMagic: Boolean,
    val ageSec: Float = 0f
)

data class ActiveDialogueState(
    val node: DialogueNode,
    val visibleChars: Int,
    val isTextComplete: Boolean
)

data class TestWorldUiState(
    val protagonist: ProtagonistDraft = ProtagonistDraft(firstName = "Viajante"),
    val worldWidth: Float = 1500f,
    val worldHeight: Float = 960f,
    val playerX: Float = 660f,
    val playerY: Float = 540f,
    val facing: FacingDirection = FacingDirection.DOWN,
    val isMoving: Boolean = false,
    val walkCycle: Float = 0f,
    val hp: Int = 100,
    val maxHp: Int = 100,
    val mp: Int = 60,
    val maxMp: Int = 60,
    // Test mode gives the character magic so the player can test the conditional Magic button
    val hasMagic: Boolean = true,
    val attackAnimSec: Float = 0f,
    val attackCooldownSec: Float = 0f,
    val castAnimSec: Float = 0f,
    val magicCooldownSec: Float = 0f,
    val npcX: Float = 840f,
    val npcY: Float = 475f,
    val npcFacing: FacingDirection = FacingDirection.LEFT,
    val dummyX: Float = 1045f,
    val dummyY: Float = 525f,
    val dummyHitFlashSec: Float = 0f,
    val signX: Float = 540f,
    val signY: Float = 450f,
    val trees: List<WorldTree> = defaultMeadowTrees(),
    val flowers: List<Wildflower> = defaultWildflowers(),
    val props: List<MeadowProp> = defaultMeadowProps(),
    val projectiles: List<MagicProjectile> = emptyList(),
    val bursts: List<MagicImpactBurst> = emptyList(),
    val floatingNumbers: List<FloatingNumber> = emptyList(),
    val nearbyInteractable: InteractableType? = null,
    val activeDialogue: ActiveDialogueState? = null,
    val statusHint: String? = null
)

fun defaultMeadowTrees(): List<WorldTree> = listOf(
    WorldTree(id = "t1", x = 350f, y = 310f, scale = 1.18f, trunkRadius = 28f, variant = 0),
    WorldTree(id = "t2", x = 580f, y = 260f, scale = 0.96f, trunkRadius = 24f, variant = 1),
    WorldTree(id = "t3", x = 960f, y = 280f, scale = 1.15f, trunkRadius = 28f, variant = 0),
    WorldTree(id = "t4", x = 1195f, y = 390f, scale = 1.06f, trunkRadius = 26f, variant = 1),
    WorldTree(id = "t5", x = 310f, y = 650f, scale = 1.10f, trunkRadius = 27f, variant = 0),
    WorldTree(id = "t6", x = 1140f, y = 710f, scale = 1.22f, trunkRadius = 30f, variant = 1),
    WorldTree(id = "t7", x = 760f, y = 760f, scale = 0.95f, trunkRadius = 24f, variant = 0)
)

fun defaultWildflowers(): List<Wildflower> = List(48) { idx ->
    val fx = 185f + ((idx * 173 + 47) % 1130)
    val fy = 185f + ((idx * 131 + 83) % 610)
    Wildflower(
        x = fx,
        y = fy,
        colorType = idx % 4,
        size = 4.2f + (idx % 3) * 1.3f,
        phaseOffset = idx * 0.65f
    )
}

enum class MeadowPropKind {
    STUMP,
    FALLEN_LOG,
    BOULDER,
    MUSHROOMS,
    ROCK_LEDGE
}

data class MeadowProp(
    val id: String,
    val x: Float,
    val y: Float,
    val kind: MeadowPropKind,
    val scale: Float = 1f,
    val solidRadius: Float = 0f
)

fun defaultMeadowProps(): List<MeadowProp> = listOf(
    MeadowProp("ledge_nw", 440f, 175f, MeadowPropKind.ROCK_LEDGE, scale = 1.1f),
    MeadowProp("ledge_ne", 830f, 172f, MeadowPropKind.ROCK_LEDGE, scale = 1.15f),
    MeadowProp("log_1", 720f, 235f, MeadowPropKind.FALLEN_LOG, scale = 1.05f, solidRadius = 22f),
    MeadowProp("stump_1", 920f, 385f, MeadowPropKind.STUMP, scale = 1.0f, solidRadius = 18f),
    MeadowProp("boulder_1", 430f, 595f, MeadowPropKind.BOULDER, scale = 1.1f, solidRadius = 22f),
    MeadowProp("boulder_2", 1185f, 560f, MeadowPropKind.BOULDER, scale = 0.95f, solidRadius = 19f),
    MeadowProp("shrooms_1", 390f, 345f, MeadowPropKind.MUSHROOMS, scale = 1.0f),
    MeadowProp("shrooms_2", 955f, 695f, MeadowPropKind.MUSHROOMS, scale = 1.1f),
    MeadowProp("shrooms_3", 615f, 715f, MeadowPropKind.MUSHROOMS, scale = 0.9f)
)

