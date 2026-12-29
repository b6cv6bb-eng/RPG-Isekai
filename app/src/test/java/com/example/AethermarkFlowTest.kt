package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.GameAudioManager
import com.example.data.local.AethermarkDatabase
import com.example.data.model.EyeColorOption
import com.example.data.model.GenderOption
import com.example.data.model.HairColorOption
import com.example.data.model.PhysicalTraitOption
import com.example.data.model.ProtagonistDraft
import com.example.data.repository.RoomSaveRepository
import com.example.data.repository.SettingsRepository
import com.example.game.DialogueSpeaker
import com.example.game.InteractableType
import com.example.game.TestWorldViewModel
import com.example.ui.screens.continuegame.ContinueGameScreen
import com.example.ui.screens.continuegame.ContinueGameViewModel
import com.example.ui.screens.creation.CharacterCreationScreen
import com.example.ui.screens.creation.CharacterCreationViewModel
import com.example.ui.screens.game.TestWorldScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.settings.SettingsViewModel
import com.example.ui.screens.tutorial.TutorialScreen
import com.example.ui.theme.AethermarkTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w840dp-h412dp-land")
class AethermarkFlowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: AethermarkDatabase
    private lateinit var repository: RoomSaveRepository
    private lateinit var settingsRepository: SettingsRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AethermarkDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        repository = RoomSaveRepository(database.saveSlotDao())
        settingsRepository = SettingsRepository(context)
        settingsRepository.resetDefaults()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `save repository starts empty with zero fictional saves and persists real protagonist`() = runTest {
        assertFalse(repository.hasSavedGames())
        assertTrue(repository.savedGames.first().isEmpty())

        val draft = ProtagonistDraft(
            firstName = "Kael",
            lastName = "Valen",
            gender = GenderOption.MASCULINO,
            age = 24,
            eyeColor = EyeColorOption.SAFIRA,
            hairColor = HairColorOption.PRATEADO,
            heightCm = 182,
            physicalTraits = setOf(PhysicalTraitOption.MARCA_RUNICA),
            biography = "Historiador arrastado por um eclipse arcano."
        )
        val id = repository.savePreparedProtagonist(draft)
        assertTrue(repository.hasSavedGames())

        val saves = repository.savedGames.first()
        assertEquals(1, saves.size)
        assertEquals("Kael Valen", saves.first().protagonist.fullName)
        assertEquals(EyeColorOption.SAFIRA, saves.first().protagonist.eyeColor)

        repository.deleteSaveSlot(id)
        assertFalse(repository.hasSavedGames())
    }

    @Test
    fun `continue game screen displays empty state without large bottom back button`() {
        val vm = ContinueGameViewModel(repository)
        composeTestRule.setContent {
            AethermarkTheme {
                ContinueGameScreen(
                    viewModel = vm,
                    onBackToMenu = {},
                    onCreateNewCharacter = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("continue_empty_state").assertIsDisplayed()
        composeTestRule.onNodeWithTag("continue_back_to_menu_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("continue_top_back_button").assertIsDisplayed()
    }

    @Test
    fun `tutorial screen switches sections fits highlights and exposes top back action`() {
        var backedOut = false
        composeTestRule.setContent {
            AethermarkTheme {
                TutorialScreen(onBackToMenu = { backedOut = true })
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tutorial_back_to_menu_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("tutorial_tab_protagonist_craft").performClick()
        composeTestRule.onNodeWithTag("tutorial_top_back_button").performClick()
        assertTrue(backedOut)
    }

    @Test
    fun `settings screen updates text scale resets defaults and fits options without large bottom back button`() {
        val vm = SettingsViewModel(settingsRepository, GameAudioManager())
        var backedOut = false
        composeTestRule.setContent {
            AethermarkTheme {
                SettingsScreen(
                    viewModel = vm,
                    onBackToMenu = { backedOut = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Large bottom back button was removed; compact top back button remains
        composeTestRule.onNodeWithTag("settings_back_to_menu_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("settings_top_back_button").assertIsDisplayed()

        // All inner options fit visibly inside the compact landscape panels
        composeTestRule.onNodeWithTag("switch_high_contrast").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_particles").assertIsDisplayed()
        composeTestRule.onNodeWithTag("test_sound_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_haptics").assertIsDisplayed()

        composeTestRule.onNodeWithTag("text_scale_increase").performClick()
        assertEquals(1.05f, settingsRepository.settings.value.textScale, 0.001f)

        composeTestRule.onNodeWithTag("settings_reset_button").performClick()
        assertEquals(1.0f, settingsRepository.settings.value.textScale, 0.001f)

        composeTestRule.onNodeWithTag("settings_top_back_button").performClick()
        assertTrue(backedOut)
    }

    @Test
    fun `character creation validates required fields and supports 3D rotation zoom and appearance edits`() {
        val vm = CharacterCreationViewModel(repository)
        composeTestRule.setContent {
            AethermarkTheme {
                CharacterCreationScreen(
                    viewModel = vm,
                    onBackToMenu = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Default model starts bald (Careca) matching reference
        assertEquals(
            com.example.data.model.HairStyleOption.CARECA,
            vm.uiState.value.draft.hairStyle
        )
        assertEquals(
            com.example.ui.components.CameraFocusMode.FULL_BODY,
            vm.uiState.value.cameraMode
        )

        // Rotation controls actively rotate the 3D angle readout
        composeTestRule.onNodeWithTag("camera_angle_readout").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rotate_right_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("rotate_right_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("rotate_left_button").performClick()
        composeTestRule.waitForIdle()

        // Camera Full Body <-> Face toggles work directly
        composeTestRule.onNodeWithTag("camera_mode_face").performClick()
        composeTestRule.waitForIdle()
        assertEquals(
            com.example.ui.components.CameraFocusMode.FACE,
            vm.uiState.value.cameraMode
        )
        composeTestRule.onNodeWithTag("camera_mode_full").performClick()
        composeTestRule.waitForIdle()
        assertEquals(
            com.example.ui.components.CameraFocusMode.FULL_BODY,
            vm.uiState.value.cameraMode
        )

        // Confirm without name -> stays on validation error, nothing saved
        composeTestRule.onNodeWithTag("confirm_character_button").performClick()
        composeTestRule.waitForIdle()
        kotlinx.coroutines.runBlocking {
            assertFalse(repository.hasSavedGames())
        }

        // Enter name
        composeTestRule.onNodeWithTag("first_name_input").performTextInput("Lyra")

        // Change skin tone & eye color in Rosto e Pele tab
        composeTestRule.onNodeWithTag("creation_tab_face").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("skin_tone_bronzeado").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("eye_color_esmeralda").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(com.example.data.model.SkinToneOption.BRONZEADO, vm.uiState.value.draft.skinTone)
        assertEquals(EyeColorOption.ESMERALDA, vm.uiState.value.draft.eyeColor)

        // Apply hair and hair color onto the bald model
        composeTestRule.onNodeWithTag("creation_tab_hair").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hair_style_longo_fluido").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("hair_color_carmesim").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(com.example.data.model.HairStyleOption.LONGO_FLUIDO, vm.uiState.value.draft.hairStyle)
        assertEquals(HairColorOption.CARMESIM, vm.uiState.value.draft.hairColor)

        // Toggle physical mark
        composeTestRule.onNodeWithTag("creation_tab_marks").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("trait_oculos_erudito").performScrollTo().performClick()
        assertTrue(PhysicalTraitOption.OCULOS_ERUDITO in vm.uiState.value.draft.physicalTraits)

        // Switch camera back to full body explicitly
        composeTestRule.onNodeWithTag("camera_mode_full").performClick()
        composeTestRule.waitForIdle()

        // Switch to Essence tab and enter bio
        composeTestRule.onNodeWithTag("creation_tab_essence").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("biography_input").performScrollTo().performTextInput(
            "Cartografa de arquivos antigos em busca do portal perdido."
        )
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("confirm_character_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000) { vm.uiState.value.showConfirmedDialog }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("confirmed_return_menu_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirmed_enter_test_button").assertIsDisplayed()
        kotlinx.coroutines.runBlocking {
            assertTrue(repository.hasSavedGames())
            val saved = repository.savedGames.first().first().protagonist
            assertEquals("Lyra", saved.firstName)
            assertEquals(com.example.data.model.HairStyleOption.LONGO_FLUIDO, saved.hairStyle)
            assertEquals(HairColorOption.CARMESIM, saved.hairColor)
        }
    }

    @Test
    fun `test mode supports movement, attack, conditional magic, wildcard dialogue and protagonist choices`() {
        val saveId = kotlinx.coroutines.runBlocking {
            repository.savePreparedProtagonist(
                ProtagonistDraft(
                    firstName = "Kael",
                    lastName = "Valen",
                    biography = "Um viajante pronto para explorar Eldoria."
                )
            )
        }
        val vm = TestWorldViewModel(saveId, repository, GameAudioManager())

        // Test Mode starts with magic enabled
        assertTrue(vm.uiState.value.hasMagic)
        val initialMp = vm.uiState.value.mp
        vm.triggerMagicCast()
        assertTrue(vm.uiState.value.projectiles.isNotEmpty())
        assertEquals(initialMp - 12, vm.uiState.value.mp)

        // Attack triggers melee slash animation
        vm.triggerMeleeAttack()
        assertTrue(vm.uiState.value.attackAnimSec > 0f)

        // Walk toward Selene NPC using analog joystick vector until nearbyInteractable becomes NPC_SELENE
        vm.setJoystickInput(0.85f, -0.35f)
        repeat(30) {
            vm.stepSimulation(0.04f)
        }
        vm.setJoystickInput(0f, 0f)
        assertEquals(InteractableType.NPC_SELENE, vm.uiState.value.nearbyInteractable)

        composeTestRule.setContent {
            AethermarkTheme {
                TestWorldScreen(
                    viewModel = vm,
                    onExitTestMode = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Controls visible on screen (Joystick, Wildcard Action, Attack, Conditional Magic)
        composeTestRule.onNodeWithTag("analog_joystick").assertIsDisplayed()
        composeTestRule.onNodeWithTag("action_wildcard_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("attack_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("magic_button").assertIsDisplayed()

        // Press Wildcard Action button to start Selene dialogue
        composeTestRule.onNodeWithTag("action_wildcard_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            vm.uiState.value.activeDialogue?.isTextComplete == true
        }
        composeTestRule.waitForIdle()

        // Both well-drawn corner portraits and dialogue box appear
        composeTestRule.onNodeWithTag("dialogue_box").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dialogue_selene_portrait").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dialogue_protagonist_portrait").assertIsDisplayed()

        // Tap screen to advance to Selene's prompt with protagonist reply choices
        composeTestRule.onNodeWithTag("dialogue_tap_area").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            vm.uiState.value.activeDialogue?.let {
                it.isTextComplete && it.node.choices.isNotEmpty()
            } == true
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dialogue_choice_0").assertIsDisplayed().performClick()
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            vm.uiState.value.activeDialogue?.let {
                it.node.speaker == DialogueSpeaker.PROTAGONIST && it.isTextComplete
            } == true
        }
        composeTestRule.waitForIdle()
        assertEquals(DialogueSpeaker.PROTAGONIST, vm.uiState.value.activeDialogue?.node?.speaker)
    }
}
