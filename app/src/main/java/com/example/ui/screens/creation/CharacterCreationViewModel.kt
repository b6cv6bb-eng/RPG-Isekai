package com.example.ui.screens.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.EyeColorOption
import com.example.data.model.GenderOption
import com.example.data.model.HairColorOption
import com.example.data.model.HairStyleOption
import com.example.data.model.OriginOption
import com.example.data.model.PersonalityTrait
import com.example.data.model.PhysicalTraitOption
import com.example.data.model.ProtagonistDraft
import com.example.data.model.SkinToneOption
import com.example.data.repository.SaveRepository
import com.example.ui.components.CameraFocusMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CreationTab {
    IDENTITY,
    FACE_SKIN,
    HAIR,
    MARKS,
    ESSENCE
}

data class CharacterCreationUiState(
    val draft: ProtagonistDraft = ProtagonistDraft(),
    val activeTab: CreationTab = CreationTab.IDENTITY,
    val cameraMode: CameraFocusMode = CameraFocusMode.FULL_BODY,
    val nameError: Boolean = false,
    val bioError: Boolean = false,
    val isSaving: Boolean = false,
    val showConfirmedDialog: Boolean = false,
    val confirmedSaveId: Long? = null,
    val hasUnsavedEdits: Boolean = false
)

class CharacterCreationViewModel(
    private val saveRepository: SaveRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharacterCreationUiState())
    val uiState: StateFlow<CharacterCreationUiState> = _uiState.asStateFlow()

    fun selectTab(tab: CreationTab) {
        val suggestedCamera = when (tab) {
            CreationTab.FACE_SKIN, CreationTab.HAIR, CreationTab.MARKS -> CameraFocusMode.FACE
            CreationTab.IDENTITY, CreationTab.ESSENCE -> CameraFocusMode.FULL_BODY
        }
        _uiState.update {
            it.copy(
                activeTab = tab,
                cameraMode = suggestedCamera
            )
        }
    }

    fun setCameraMode(mode: CameraFocusMode) {
        _uiState.update { it.copy(cameraMode = mode) }
    }

    fun updateFirstName(value: String) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(firstName = value.take(28)),
                nameError = false,
                hasUnsavedEdits = true
            )
        }
    }

    fun updateLastName(value: String) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(lastName = value.take(28)),
                hasUnsavedEdits = true
            )
        }
    }

    fun updateGender(gender: GenderOption) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(gender = gender),
                hasUnsavedEdits = true
            )
        }
    }

    fun updateAge(age: Int) {
        val clamped = age.coerceIn(16, 65)
        _uiState.update {
            it.copy(
                draft = it.draft.copy(age = clamped),
                hasUnsavedEdits = true
            )
        }
    }

    fun updateSkinTone(skinTone: SkinToneOption) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(skinTone = skinTone),
                hasUnsavedEdits = true
            )
        }
    }

    fun updateEyeColor(eyeColor: EyeColorOption) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(eyeColor = eyeColor),
                hasUnsavedEdits = true
            )
        }
    }

    fun updateHairStyle(hairStyle: HairStyleOption) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(hairStyle = hairStyle),
                hasUnsavedEdits = true
            )
        }
    }

    fun updateHairColor(hairColor: HairColorOption) {
        _uiState.update { state ->
            val effectiveStyle = if (state.draft.hairStyle == HairStyleOption.CARECA) {
                HairStyleOption.CURTO_DESFIADO
            } else {
                state.draft.hairStyle
            }
            state.copy(
                draft = state.draft.copy(
                    hairColor = hairColor,
                    hairStyle = effectiveStyle
                ),
                hasUnsavedEdits = true
            )
        }
    }

    fun updateHeightCm(heightCm: Int) {
        val clamped = heightCm.coerceIn(150, 205)
        _uiState.update {
            it.copy(
                draft = it.draft.copy(heightCm = clamped),
                hasUnsavedEdits = true
            )
        }
    }

    fun togglePhysicalTrait(trait: PhysicalTraitOption) {
        _uiState.update { state ->
            val current = state.draft.physicalTraits
            val updated = if (trait in current) current - trait else current + trait
            state.copy(
                draft = state.draft.copy(physicalTraits = updated),
                hasUnsavedEdits = true
            )
        }
    }

    fun updateVisualNotes(value: String) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(visualNotes = value.take(120)),
                hasUnsavedEdits = true
            )
        }
    }

    fun updatePersonality(personality: PersonalityTrait) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(personality = personality),
                hasUnsavedEdits = true
            )
        }
    }

    fun updateOrigin(origin: OriginOption) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(origin = origin),
                hasUnsavedEdits = true
            )
        }
    }

    fun updateCustomOriginDetail(value: String) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(customOriginDetail = value.take(160)),
                hasUnsavedEdits = true
            )
        }
    }

    fun updateBiography(value: String) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(biography = value.take(360)),
                bioError = false,
                hasUnsavedEdits = true
            )
        }
    }

    fun confirmCharacter() {
        val current = _uiState.value
        val missingName = current.draft.firstName.trim().isEmpty()
        val missingBio = current.draft.biography.trim().isEmpty()

        if (missingName || missingBio) {
            val targetTab = if (missingName) CreationTab.IDENTITY else CreationTab.ESSENCE
            _uiState.update {
                it.copy(
                    nameError = missingName,
                    bioError = missingBio,
                    activeTab = targetTab,
                    cameraMode = CameraFocusMode.FULL_BODY
                )
            }
            return
        }

        if (current.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val savedId = saveRepository.savePreparedProtagonist(current.draft)
            _uiState.update {
                it.copy(
                    isSaving = false,
                    showConfirmedDialog = true,
                    confirmedSaveId = savedId,
                    hasUnsavedEdits = false
                )
            }
        }
    }

    fun dismissConfirmedDialog() {
        _uiState.update { it.copy(showConfirmedDialog = false) }
    }
}
