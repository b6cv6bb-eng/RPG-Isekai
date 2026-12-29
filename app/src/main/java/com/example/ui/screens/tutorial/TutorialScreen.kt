package com.example.ui.screens.tutorial

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AstralDustOverlay
import com.example.ui.components.FantasyActionButton
import com.example.ui.components.FantasyButtonVariant
import com.example.ui.components.GildedDivider
import com.example.ui.components.OrnatePanel
import com.example.ui.theme.AgedSilver
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.BrassHairline
import com.example.ui.theme.ElevatedBronzeSlate
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.LocalGameSettings
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.RunicSlate

private enum class TutorialSection(
    val titleRes: Int,
    val icon: ImageVector,
    val heading: String,
    val lead: String,
    val highlights: List<Pair<String, String>>
) {
    ISEKAI_CALL(
        titleRes = R.string.tutorial_tab_isekai,
        icon = Icons.Filled.AutoAwesome,
        heading = "O Chamado Entre Mundos",
        lead = "Em Aethermark, você desperta em Eldoria — um continente marcado por antigas cidadelas, pactos esquecidos e fendas astrais que atravessam o véu da realidade.",
        highlights = listOf(
            "Proposta Isekai Autêntica" to "Você não nasce como um herói genérico: suas memórias da vida anterior influenciam como o protagonista interpreta magia, costumes e dilemas morais.",
            "Narrativa & Atmosfera" to "Cada região combina fantasia medieval clássica com fenômenos arcanos ligados à convergência dos dois mundos.",
            "Ritmo Deliberado" to "O jogo prioriza imersão, leitura clara e decisões significativas antes de acelerar para confrontos."
        )
    ),
    PROTAGONIST_CRAFT(
        titleRes = R.string.tutorial_tab_creation,
        icon = Icons.Filled.FaceRetouchingNatural,
        heading = "Identidade do Protagonista",
        lead = "Antes de cruzar o portal, você molda quem é este viajante — do nome e traços físicos às marcas sutis que permanecem após a reencarnação.",
        highlights = listOf(
            "Aparência em Tempo Real" to "Cada escolha de pele, olhos, penteado, estatura e sinais visuais atualiza imediatamente o retrato do protagonista.",
            "Essência & Origem" to "Sua profissão ou contexto anterior à travessia, aliado à personalidade dominante, estabelece a base interpretativa da jornada.",
            "Registro Coeso" to "Todas as informações preenchidas são validadas e preservadas com segurança para o início futuro da campanha."
        )
    ),
    WORLD_INTERACTION(
        titleRes = R.string.tutorial_tab_world,
        icon = Icons.Filled.Explore,
        heading = "Como Interagir com o Mundo",
        lead = "Nas próximas etapas do desenvolvimento, Eldoria responderá às escolhas, alianças e observações feitas ao longo da exploração.",
        highlights = listOf(
            "Decisões & Reputação" to "Diálogos e ações moldarão como guildas, nobres e ordens arcanas reagem à presença de um forasteiro de outro mundo.",
            "Exploração Guiada" to "Cidades fortificadas, arquivos antigos e santuários serão desbravados por cenas interativas, eventos e rotas ramificadas.",
            "Evolução Gradual" to "Sistemas de combate, atributos e inventário serão integrados progressivamente sobre a identidade criada nesta etapa inicial."
        )
    ),
    CHRONICLES_SAVES(
        titleRes = R.string.tutorial_tab_saves,
        icon = Icons.Filled.HistoryEdu,
        heading = "Crônicas & Salvamentos",
        lead = "O livro do destino registra apenas jornadas reais confirmadas por você, mantendo seus protagonistas prontos para retornar a qualquer momento.",
        highlights = listOf(
            "Zero Dados Fictícios" to "A tela Continuar Jogo consulta diretamente o banco local do dispositivo e exibe somente crônicas verdadeiramente salvas.",
            "Retrato e Metadados" to "Cada registro guarda o retrato visual do personagem, sua origem, data do salvamento e o capítulo atual.",
            "Estrutura Escalável" to "O formato de salvamento já foi projetado para suportar capítulos, inventário e progresso futuro sem perda de dados."
        )
    )
}

@Composable
fun TutorialScreen(
    onBackToMenu: () -> Unit
) {
    var selectedSection by rememberSaveable { mutableStateOf(TutorialSection.ISEKAI_CALL) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianVoid, MidnightSlate, ObsidianVoid)
                )
            )
            .testTag("tutorial_screen")
    ) {
        if (LocalGameSettings.current.astralParticlesEnabled) {
            AstralDustOverlay(particleCount = 10)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToMenu,
                    modifier = Modifier.testTag("tutorial_top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = AstralGoldLight
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.tutorial_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = AstralGoldLight
                    )
                    Text(
                        text = stringResource(R.string.tutorial_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = AgedSilver
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = ImperialGold.copy(alpha = 0.85f),
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            GildedDivider(modifier = Modifier.widthIn(max = 960.dp))
            Spacer(modifier = Modifier.height(8.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 960.dp)
                    .fillMaxWidth()
            ) {
                val isWide = maxWidth >= 560.dp

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .width(210.dp)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TutorialSection.entries.forEach { section ->
                                TutorialSectionTab(
                                    section = section,
                                    selected = section == selectedSection,
                                    onClick = { selectedSection = section },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        TutorialSectionContent(
                            section = selectedSection,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TutorialSection.entries.forEach { section ->
                                TutorialSectionTab(
                                    section = section,
                                    selected = section == selectedSection,
                                    onClick = { selectedSection = section }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        TutorialSectionContent(
                            section = selectedSection,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            FantasyActionButton(
                text = stringResource(R.string.action_back_to_menu),
                leadingIcon = Icons.AutoMirrored.Filled.ArrowBack,
                variant = FantasyButtonVariant.SECONDARY_RUNIC,
                onClick = onBackToMenu,
                testTag = "tutorial_back_to_menu_button",
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TutorialSectionTab(
    section: TutorialSection,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("tutorial_tab_${section.name.lowercase()}"),
        shape = shape,
        color = if (selected) ElevatedBronzeSlate else RunicSlate.copy(alpha = 0.7f),
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) ImperialGold else BrassHairline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = section.icon,
                contentDescription = null,
                tint = if (selected) AstralGoldLight else AgedSilver,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(section.titleRes),
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ParchmentIvory else AgedSilver
            )
        }
    }
}

@Composable
private fun TutorialSectionContent(
    section: TutorialSection,
    modifier: Modifier = Modifier
) {
    OrnatePanel(modifier = modifier) {
        AnimatedContent(
            targetState = section,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
            label = "tutorial_content"
        ) { active ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = ImperialGold.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AntiqueBrass)
                    ) {
                        Icon(
                            imageVector = active.icon,
                            contentDescription = null,
                            tint = AstralGoldLight,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(24.dp)
                        )
                    }
                    Text(
                        text = active.heading,
                        style = MaterialTheme.typography.headlineMedium,
                        color = AstralGoldLight
                    )
                }

                Text(
                    text = active.lead,
                    style = MaterialTheme.typography.titleLarge,
                    color = ParchmentIvory
                )

                GildedDivider(accentColor = AstralTeal.copy(alpha = 0.7f))

                active.highlights.forEach { (title, body) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(RunicSlate.copy(alpha = 0.65f))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = AstralTeal,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = AstralGoldLight
                            )
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AgedSilver
                            )
                        }
                    }
                }
            }
        }
    }
}
