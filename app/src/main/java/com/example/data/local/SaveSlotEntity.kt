package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.EyeColorOption
import com.example.data.model.GenderOption
import com.example.data.model.HairColorOption
import com.example.data.model.HairStyleOption
import com.example.data.model.OriginOption
import com.example.data.model.PersonalityTrait
import com.example.data.model.PhysicalTraitOption
import com.example.data.model.ProtagonistDraft
import com.example.data.model.SaveSlot
import com.example.data.model.SkinToneOption

@Entity(tableName = "save_slots")
data class SaveSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val genderName: String,
    val age: Int,
    val skinToneName: String,
    val eyeColorName: String,
    val hairStyleName: String,
    val hairColorName: String,
    val heightCm: Int,
    val physicalTraitsSerialized: String,
    val visualNotes: String,
    val personalityName: String,
    val originName: String,
    val customOriginDetail: String,
    val biography: String,
    // Future-proof fields reserved for subsequent RPG development stages
    val schemaVersion: Int = 1,
    val chapterLabel: String = "Prólogo • Despertar",
    val worldLocation: String = "Limiar da Convergência",
    val playTimeSeconds: Long = 0L,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain(): SaveSlot {
        val traits = physicalTraitsSerialized
            .split(",")
            .mapNotNull { token ->
                val trimmed = token.trim()
                if (trimmed.isEmpty()) null
                else runCatching { PhysicalTraitOption.valueOf(trimmed) }.getOrNull()
            }
            .toSet()

        val draft = ProtagonistDraft(
            firstName = firstName,
            lastName = lastName,
            gender = runCatching { GenderOption.valueOf(genderName) }.getOrDefault(GenderOption.MASCULINO),
            age = age,
            skinTone = runCatching { SkinToneOption.valueOf(skinToneName) }.getOrDefault(SkinToneOption.MARFIM_DOURADO),
            eyeColor = runCatching { EyeColorOption.valueOf(eyeColorName) }.getOrDefault(EyeColorOption.AMBAR),
            hairStyle = runCatching { HairStyleOption.valueOf(hairStyleName) }.getOrDefault(HairStyleOption.CURTO_DESFIADO),
            hairColor = runCatching { HairColorOption.valueOf(hairColorName) }.getOrDefault(HairColorOption.OBSIDIANA),
            heightCm = heightCm,
            physicalTraits = traits,
            visualNotes = visualNotes,
            personality = runCatching { PersonalityTrait.valueOf(personalityName) }.getOrDefault(PersonalityTrait.RESOLUTO),
            origin = runCatching { OriginOption.valueOf(originName) }.getOrDefault(OriginOption.HISTORIADOR_ARQUIVOS),
            customOriginDetail = customOriginDetail,
            biography = biography
        )

        return SaveSlot(
            id = id,
            protagonist = draft,
            chapterLabel = chapterLabel,
            worldLocation = worldLocation,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = updatedAtMillis
        )
    }

    companion object {
        fun fromProtagonist(
            draft: ProtagonistDraft,
            nowMillis: Long = System.currentTimeMillis()
        ): SaveSlotEntity = SaveSlotEntity(
            firstName = draft.firstName.trim(),
            lastName = draft.lastName.trim(),
            genderName = draft.gender.name,
            age = draft.age,
            skinToneName = draft.skinTone.name,
            eyeColorName = draft.eyeColor.name,
            hairStyleName = draft.hairStyle.name,
            hairColorName = draft.hairColor.name,
            heightCm = draft.heightCm,
            physicalTraitsSerialized = draft.physicalTraits.joinToString(",") { it.name },
            visualNotes = draft.visualNotes.trim(),
            personalityName = draft.personality.name,
            originName = draft.origin.name,
            customOriginDetail = draft.customOriginDetail.trim(),
            biography = draft.biography.trim(),
            createdAtMillis = nowMillis,
            updatedAtMillis = nowMillis
        )
    }
}
