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
import com.example.data.AppContainer
import com.example.ui.screens.continuegame.ContinueGameScreen
import com.example.ui.screens.continuegame.ContinueGameViewModel
import com.example.ui.screens.creation.CharacterCreationScreen
import com.example.ui.screens.creation.CharacterCreationViewModel
import com.example.ui.screens.loading.LoadingScreen
import com.example.ui.screens.loading.LoadingViewModel
import com.example.ui.screens.menu.MainMenuScreen
import com.example.ui.screens.menu.MainMenuViewModel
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

@Composable
fun AethermarkNavHost(appContainer: AppContainer) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = LoadingRoute,
        enterTransition = {
            fadeIn(animationSpec = tween(320)) +
                slideInHorizontally(animationSpec = tween(320)) { it / 16 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(260))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(260)) +
                slideOutHorizontally(animationSpec = tween(260)) { it / 16 }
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
                    navController.navigate(CharacterCreationRoute) {
                        launchSingleTop = true
                    }
                },
                onContinueGame = {
                    navController.navigate(ContinueGameRoute) {
                        launchSingleTop = true
                    }
                },
                onOpenTutorial = {
                    navController.navigate(TutorialRoute) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<TutorialRoute> {
            TutorialScreen(
                onBackToMenu = { navController.popBackStack() }
            )
        }

        composable<CharacterCreationRoute> {
            val vm: CharacterCreationViewModel = viewModel(
                factory = simpleFactory { CharacterCreationViewModel(appContainer.saveRepository) }
            )
            CharacterCreationScreen(
                viewModel = vm,
                onBackToMenu = { navController.popBackStack() }
            )
        }

        composable<ContinueGameRoute> {
            val vm: ContinueGameViewModel = viewModel(
                factory = simpleFactory { ContinueGameViewModel(appContainer.saveRepository) }
            )
            ContinueGameScreen(
                viewModel = vm,
                onBackToMenu = { navController.popBackStack() },
                onCreateNewCharacter = {
                    navController.navigate(CharacterCreationRoute) {
                        popUpTo<MainMenuRoute>()
                        launchSingleTop = true
                    }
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
