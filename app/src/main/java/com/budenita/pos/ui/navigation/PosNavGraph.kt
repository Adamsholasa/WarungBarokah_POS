package com.budenita.pos.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.budenita.pos.AppContainer
import com.budenita.pos.ui.screens.MainShellScreen
import com.budenita.pos.ui.screens.auth.ChangePasswordDialog
import com.budenita.pos.ui.screens.auth.ForgotPasswordScreen
import com.budenita.pos.ui.screens.auth.LoginScreen
import com.budenita.pos.ui.screens.auth.RegisterScreen
import com.budenita.pos.ui.screens.riwayat.RiwayatTransaksiScreen
import com.budenita.pos.ui.splash.BarokahSplashScreen

@Composable
fun PosNavGraph(
    appContainer: AppContainer,
    isRecoveryDeepLinkActive: Boolean = false,
    onConsumeRecoveryDeepLink: () -> Unit = {}
) {
    val sessionLoggedIn by appContainer.authRepository.isLoggedInFlow
        .collectAsStateWithLifecycle(initialValue = null)

    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val isOnSplash = currentBackStackEntry?.destination?.route == Screen.Splash.route

    val enterEasing = remember { CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f) }
    val exitEasing = remember { CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f) }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            enterTransition = {
                if (initialState.destination.route == Screen.Splash.route) {
                    fadeIn(animationSpec = tween(320, easing = enterEasing))
                } else {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(340, easing = enterEasing)
                    ) + fadeIn(animationSpec = tween(260, easing = enterEasing))
                }
            },
            exitTransition = {
                if (initialState.destination.route == Screen.Splash.route) {
                    fadeOut(animationSpec = tween(220, easing = exitEasing))
                } else {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(260, easing = exitEasing)
                    ) + fadeOut(animationSpec = tween(200, easing = exitEasing))
                }
            },
            popEnterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(320, easing = enterEasing)
                ) + fadeIn(animationSpec = tween(240, easing = enterEasing))
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(260, easing = exitEasing)
                ) + fadeOut(animationSpec = tween(200, easing = exitEasing))
            }
        ) {
            composable(Screen.Splash.route) {
                var splashAnimationFinished by remember { mutableStateOf(false) }

                LaunchedEffect(splashAnimationFinished, sessionLoggedIn) {
                    if (splashAnimationFinished && sessionLoggedIn != null) {
                        val targetRoute = if (sessionLoggedIn == true) {
                            Screen.MainShell.route
                        } else {
                            Screen.Login.route
                        }
                        navController.navigate(targetRoute) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }

                BarokahSplashScreen(
                    onFinished = { splashAnimationFinished = true }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    authRepository = appContainer.authRepository,
                    onLoginSuccess = {
                        navController.navigate(Screen.MainShell.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    },
                    onNavigateToForgotPassword = {
                        navController.navigate(Screen.ForgotPassword.route)
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    authRepository = appContainer.authRepository,
                    onRegisterSuccess = {
                        navController.navigate(Screen.MainShell.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    authRepository = appContainer.authRepository,
                    onResetComplete = {
                        navController.navigate(Screen.MainShell.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.MainShell.route) {
                MainShellScreen(
                    appContainer = appContainer,
                    onOpenRiwayat = {
                        navController.navigate(Screen.RiwayatTransaksi.route)
                    },
                    onLogoutSuccess = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.MainShell.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.RiwayatTransaksi.route) {
                RiwayatTransaksiScreen(
                    transaksiRepository = appContainer.transaksiRepository,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        if (isRecoveryDeepLinkActive && !isOnSplash) {
            ChangePasswordDialog(
                authRepository = appContainer.authRepository,
                title = "Atur Kata Sandi Baru",
                subtitle = "Tautan pemulihan terverifikasi. Masukkan kata sandi baru Anda.",
                onSuccess = {
                    onConsumeRecoveryDeepLink()
                },
                onDismiss = onConsumeRecoveryDeepLink
            )
        }
    }
}
