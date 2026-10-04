package com.sidekit.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sidekit.app.ui.screens.calibration.CalibrationScreen
import com.sidekit.app.ui.screens.flashlight.FlashlightScreen
import com.sidekit.app.ui.screens.hub.ToolsHubScreen
import com.sidekit.app.ui.screens.ruler.RulerScreen

sealed class Screen(val route: String) {
    object Hub : Screen("tools_hub")
    object Ruler : Screen("screen_ruler")
    object Calibration : Screen("calibration_wizard")
    object Flashlight : Screen("screen_flashlight")
}

@Composable
fun SidekitNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Hub.route,
        modifier = modifier
    ) {
        composable(
            route = Screen.Hub.route,
            enterTransition = {
                fadeIn(animationSpec = tween(250))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(200))
            }
        ) {
            ToolsHubScreen(
                onNavigateToRuler = {
                    navController.navigate(Screen.Ruler.route)
                },
                onNavigateToCalibration = {
                    navController.navigate(Screen.Calibration.route)
                },
                onNavigateToFlashlight = {
                    navController.navigate(Screen.Flashlight.route)
                }
            )
        }

        composable(
            route = Screen.Ruler.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(300)
                ) + fadeIn(animationSpec = tween(300))
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(300))
            }
        ) {
            RulerScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToCalibration = {
                    navController.navigate(Screen.Calibration.route)
                }
            )
        }

        composable(
            route = Screen.Calibration.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(320)
                ) + fadeIn(animationSpec = tween(320))
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Down,
                    animationSpec = tween(280)
                ) + fadeOut(animationSpec = tween(280))
            }
        ) {
            CalibrationScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Flashlight.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(300)
                ) + fadeIn(animationSpec = tween(300))
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(300))
            }
        ) {
            FlashlightScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
