package com.example.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.AppContainer
import com.example.game.TestWorldViewModel
import com.example.ui.screens.continuegame.ContinueGameScreen
import com.example.ui.screens.continuegame.ContinueGameViewModel
import com.example.ui.screens.creation.CharacterCreationScreen
import com.example.ui.screens.creation.CharacterCreationViewModel
import com.example.ui.screens.game.TestWorldScreen
import com.example.ui.screens.loading.LoadingScreen
import com.example.ui.screens.loading.LoadingViewModel
import com.example.ui.screens.menu.MainMenuScreen
import com.example.ui.screens.menu.MainMenuViewModel
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.settings.SettingsViewModel
import com.example.ui.screens.tutorial.TutorialScreen
import kotlinx.serialization.Serializable

@Serializable
object LoadingRoute

@Serializable
object MainMenuRoute

@Serializable
object TutorialRoute

@Serializable
object CharacterCreationRoute

@Serializable
object ContinueGameRoute

@Serializable
object SettingsRoute

@Serializable
data class TestWorldRoute(val saveSlotId: Long)

@Composable
fun AethermarkNavHost(appContainer: AppContainer) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = LoadingRoute,
        enterTransition = {
            fadeIn(animationSpec = tween(280)) +
                slideInHorizontally(animationSpec = tween(280)) { it / 18 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(220))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(260))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(220)) +
                slideOutHorizontally(animationSpec = tween(220)) { it / 18 }
        }
    ) {
        composable<LoadingRoute> {
            val vm: LoadingViewModel = viewModel()
            LoadingScreen(
                viewModel = vm,
                onLoadingFinished = {
                    navController.navigate(MainMenuRoute) {
                        popUpTo<LoadingRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<MainMenuRoute> {
            val vm: MainMenuViewModel = viewModel(
                factory = simpleFactory { MainMenuViewModel(appContainer.saveRepository) }
            )
            MainMenuScreen(
                viewModel = vm,
                onStartGame = {
                    appContainer.audioManager.playUiClick(isConfirm = true)
                    navController.navigate(CharacterCreationRoute) {
                        launchSingleTop = true
                    }
                },
                onContinueGame = {
                    appContainer.audioManager.playUiClick()
                    navController.navigate(ContinueGameRoute) {
                        launchSingleTop = true
                    }
                },
                onOpenTutorial = {
                    appContainer.audioManager.playUiClick()
                    navController.navigate(TutorialRoute) {
                        launchSingleTop = true
                    }
                },
                onOpenSettings = {
                    appContainer.audioManager.playUiClick()
                    navController.navigate(SettingsRoute) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<TutorialRoute> {
            TutorialScreen(
                onBackToMenu = {
                    appContainer.audioManager.playUiClick()
                    navController.popBackStack()
                }
            )
        }

        composable<SettingsRoute> {
            val vm: SettingsViewModel = viewModel(
                factory = simpleFactory {
                    SettingsViewModel(appContainer.settingsRepository, appContainer.audioManager)
                }
            )
            SettingsScreen(
                viewModel = vm,
                onBackToMenu = {
                    appContainer.audioManager.playUiClick()
                    navController.popBackStack()
                }
            )
        }

        composable<CharacterCreationRoute> {
            val vm: CharacterCreationViewModel = viewModel(
                factory = simpleFactory { CharacterCreationViewModel(appContainer.saveRepository) }
            )
            CharacterCreationScreen(
                viewModel = vm,
                onBackToMenu = {
                    appContainer.audioManager.playUiClick()
                    navController.popBackStack()
                },
                onEnterTestMode = { saveId ->
                    appContainer.audioManager.playUiClick(isConfirm = true)
                    navController.navigate(TestWorldRoute(saveId)) {
                        popUpTo<MainMenuRoute>()
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<ContinueGameRoute> {
            val vm: ContinueGameViewModel = viewModel(
                factory = simpleFactory { ContinueGameViewModel(appContainer.saveRepository) }
            )
            ContinueGameScreen(
                viewModel = vm,
                onBackToMenu = {
                    appContainer.audioManager.playUiClick()
                    navController.popBackStack()
                },
                onCreateNewCharacter = {
                    appContainer.audioManager.playUiClick(isConfirm = true)
                    navController.navigate(CharacterCreationRoute) {
                        popUpTo<MainMenuRoute>()
                        launchSingleTop = true
                    }
                },
                onEnterTestMode = { saveId ->
                    appContainer.audioManager.playUiClick(isConfirm = true)
                    navController.navigate(TestWorldRoute(saveId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<TestWorldRoute> { backStackEntry ->
            val route: TestWorldRoute = backStackEntry.toRoute()
            val vm: TestWorldViewModel = viewModel(
                factory = simpleFactory {
                    TestWorldViewModel(
                        saveSlotId = route.saveSlotId,
                        saveRepository = appContainer.saveRepository,
                        audioManager = appContainer.audioManager
                    )
                }
            )
            TestWorldScreen(
                viewModel = vm,
                onExitTestMode = {
                    appContainer.audioManager.playUiClick()
                    navController.popBackStack()
                }
            )
        }
    }
}

private inline fun <reified VM : ViewModel> simpleFactory(
    crossinline creator: () -> VM
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return creator() as T
    }
}
