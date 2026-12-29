package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class GenderOption(val label: String) {
    MASCULINO("Masculino"),
    FEMININO("Feminino"),
    ANDROGINO("Andrógino")
}

enum class SkinToneOption(val label: String, val color: Color, val shadowColor: Color) {
    PORCELANA("Porcelana", Color(0xFFF3D9CA), Color(0xFFD9B4A0)),
    MARFIM_DOURADO("Marfim Dourado", Color(0xFFE5BD9E), Color(0xFFC59674)),
    BRONZEADO("Bronzeado", Color(0xFFC68E64), Color(0xFFA16B43)),
    AMBAR_QUENTE("Âmbar Quente", Color(0xFF965E3D), Color(0xFF724328)),
    EBANO("Ébano Profundo", Color(0xFF5D3A29), Color(0xFF3F2519)),
    ASTRAL("Pálido Astral", Color(0xFFD8DFEA), Color(0xFFAAB4C8))
}

enum class EyeColorOption(val label: String, val color: Color, val glowColor: Color) {
    AMBAR("Âmbar Dourado", Color(0xFFE2A832), Color(0xFFF7D57E)),
    ESMERALDA("Esmeralda", Color(0xFF33B584), Color(0xFF7CEBC0)),
    SAFIRA("Safira", Color(0xFF3E8BE0), Color(0xFF8CC4FF)),
    RUBI("Rubi Carmesim", Color(0xFFD4435A), Color(0xFFFF8A9C)),
    AMETISTA("Ametista", Color(0xFF9B6CE8), Color(0xFFD1B3FF)),
    PRATA("Prata Lunar", Color(0xFFC4D3E3), Color(0xFFF0F6FC)),
    OBSIDIANA("Obsidiana", Color(0xFF33394A), Color(0xFF6B7591))
}

enum class HairStyleOption(val label: String) {
    CARECA("Careca"),
    CURTO_DESFIADO("Curto Desfiado"),
    LONGO_FLUIDO("Longo Fluido"),
    TRANCA_REAL("Trança Real"),
    CORTE_ASSIMETRICO("Assimétrico"),
    ONDULADO_NOBRE("Ondulado Nobre"),
    COQUE_GUERREIRO("Preso em Coque")
}

enum class HairColorOption(val label: String, val color: Color, val highlightColor: Color) {
    OBSIDIANA("Negro Ébano", Color(0xFF1A1E2B), Color(0xFF343B52)),
    CASTANHO("Castanho Nogueira", Color(0xFF5B3B28), Color(0xFF80563D)),
    DOURADO("Louro Solar", Color(0xFFD2A548), Color(0xFFF0CE7B)),
    PRATEADO("Prata Lunar", Color(0xFFBFC7D4), Color(0xFFE8EEF5)),
    CARMESIM("Carmesim", Color(0xFF8E2B3A), Color(0xFFB84758)),
    AZUL_NOITE("Azul Meia-Noite", Color(0xFF213761), Color(0xFF3E629E)),
    BRANCO_ASTRAL("Branco Astral", Color(0xFFEAEFF7), Color(0xFFFFFFFF))
}

enum class PhysicalTraitOption(val label: String) {
    CICATRIZ_OLHO("Cicatriz no Olho"),
    MARCA_RUNICA("Marca Rúnica"),
    SARDAS("Sardas Sutis"),
    OCULOS_ERUDITO("Óculos de Erudito"),
    OLHAR_ASTRAL("Brilho Astral"),
    PORTE_ATLETICO("Porte Atlético"),
    ORELHAS_ELFICAS("Traços Élficos"),
    TATUAGEM_ANTIGA("Selo no Pescoço")
}

enum class HeightCategory(val label: String) {
    BAIXA("Baixa Estatura"),
    MEDIA("Estatura Média"),
    ALTA("Alta Estatura"),
    IMPONENTE("Porte Imponente");

    companion object {
        fun fromCm(cm: Int): HeightCategory = when {
            cm < 165 -> BAIXA
            cm < 180 -> MEDIA
            cm < 192 -> ALTA
            else -> IMPONENTE
        }
    }
}

enum class PersonalityTrait(val label: String, val description: String) {
    RESOLUTO("Resoluto", "Firme diante do desconhecido e fiel aos próprios votos."),
    ESTRATEGISTA("Estrategista", "Observa antes de agir e antecipa consequências."),
    EMPATICO("Empático", "Cria laços genuínos mesmo em terras hostis."),
    ENIGMATICO("Enigmático", "Guarda memórias e intenções sob calma serena."),
    CURIOSO("Curioso", "Fascinado por ruínas antigas, magia e mistérios."),
    ESTOICO("Estoico", "Mantém equilíbrio absoluto sob pressão extrema.")
}

enum class OriginOption(val label: String, val summary: String, val auraColor: Color) {
    ESTUDANTE_SOLITARIO(
        "Estudante Solitário",
        "Entre livros e madrugadas silenciosas, o chamado rasgou o céu.",
        Color(0xFF3E8BE0)
    ),
    ENGENHEIRO_EXAUSTO(
        "Engenheiro Exausto",
        "Mente analítica acostumada a decifrar sistemas complexos.",
        Color(0xFF3EC6B6)
    ),
    HISTORIADOR_ARQUIVOS(
        "Historiador de Arquivos",
        "Guardião de textos antigos atraído por eras esquecidas.",
        Color(0xFFD4AF37)
    ),
    MEDICO_PLANTAO(
        "Médico de Plantão",
        "Mãos treinadas para preservar vidas no limite do impossível.",
        Color(0xFF4FB887)
    ),
    ARTISTA_ERRANTE(
        "Artista Errante",
        "Olhar sensível capaz de enxergar beleza em ruínas e sombras.",
        Color(0xFF9B6CE8)
    ),
    ORIGEM_PERSONALIZADA(
        "Outra Origem",
        "Defina livremente o passado que antecedeu sua travessia.",
        Color(0xFFC44D5E)
    )
}

data class ProtagonistDraft(
    val firstName: String = "",
    val lastName: String = "",
    val gender: GenderOption = GenderOption.MASCULINO,
    val age: Int = 21,
    val skinTone: SkinToneOption = SkinToneOption.PORCELANA,
    val eyeColor: EyeColorOption = EyeColorOption.OBSIDIANA,
    val hairStyle: HairStyleOption = HairStyleOption.CARECA,
    val hairColor: HairColorOption = HairColorOption.CASTANHO,
    val heightCm: Int = 175,
    val physicalTraits: Set<PhysicalTraitOption> = emptySet(),
    val visualNotes: String = "",
    val personality: PersonalityTrait = PersonalityTrait.RESOLUTO,
    val origin: OriginOption = OriginOption.HISTORIADOR_ARQUIVOS,
    val customOriginDetail: String = "",
    val biography: String = ""
) {
    val fullName: String
        get() = listOf(firstName.trim(), lastName.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")

    val heightCategory: HeightCategory
        get() = HeightCategory.fromCm(heightCm)
}

data class SaveSlot(
    val id: Long,
    val protagonist: ProtagonistDraft,
    val chapterLabel: String,
    val worldLocation: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)
