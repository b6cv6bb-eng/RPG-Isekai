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
import com.example.ui.screens.continuegame.ContinueGameScreen
import com.example.ui.screens.continuegame.ContinueGameViewModel
import com.example.ui.screens.creation.CharacterCreationScreen
import com.example.ui.screens.creation.CharacterCreationViewModel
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
@Config(sdk = [36])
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
    fun `continue game screen displays empty state when no saved games exist`() {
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
    }

    @Test
    fun `tutorial screen switches sections and exposes back action`() {
        var backedOut = false
        composeTestRule.setContent {
            AethermarkTheme {
                TutorialScreen(onBackToMenu = { backedOut = true })
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tutorial_tab_protagonist_craft").performClick()
        composeTestRule.onNodeWithTag("tutorial_back_to_menu_button").performClick()
        assertTrue(backedOut)
    }

    @Test
    fun `settings screen updates text scale and resets defaults`() {
        val vm = SettingsViewModel(settingsRepository, GameAudioManager())
        composeTestRule.setContent {
            AethermarkTheme {
                SettingsScreen(
                    viewModel = vm,
                    onBackToMenu = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("text_scale_increase").performClick()
        assertEquals(1.05f, settingsRepository.settings.value.textScale, 0.001f)

        composeTestRule.onNodeWithTag("settings_reset_button").performClick()
        assertEquals(1.0f, settingsRepository.settings.value.textScale, 0.001f)
    }

    @Test
    fun `character creation validates required fields and persists valid protagonist`() = runTest {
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

        // Confirm without name -> stays on validation error, nothing saved
        composeTestRule.onNodeWithTag("confirm_character_button").performClick()
        composeTestRule.waitForIdle()
        assertFalse(repository.hasSavedGames())

        // Enter name
        composeTestRule.onNodeWithTag("first_name_input").performTextInput("Lyra")
        // Test hair grid tab & camera toggle
        composeTestRule.onNodeWithTag("creation_tab_hair").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("camera_mode_full").performClick()
        // Switch to Essence tab and enter bio
        composeTestRule.onNodeWithTag("creation_tab_essence").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("biography_input").performScrollTo().performTextInput(
            "Cartógrafa de arquivos antigos em busca do portal perdido."
        )
        composeTestRule.onNodeWithTag("confirm_character_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("confirmed_return_menu_button").assertIsDisplayed()
        assertTrue(repository.hasSavedGames())
        assertEquals("Lyra", repository.savedGames.first().first().protagonist.firstName)
    }
}
