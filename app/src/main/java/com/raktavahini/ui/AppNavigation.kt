package com.raktavahini.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.raktavahini.ui.screens.*
import com.raktavahini.ui.viewmodels.MainViewModel

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(navController: NavHostController, viewModel: MainViewModel, startDestination: String) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                viewModel = viewModel, 
                onNavigateToSignup = {
                    navController.navigate("signup")
                }, 
                onNavigateToForgotPassword = {
                    navController.navigate("forgot_password")
                },
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("forgot_password") {
            ForgotPasswordScreen(viewModel, onBackToLogin = {
                navController.popBackStack()
            })
        }
        composable("signup") {
            SignupScreen(viewModel, onSignupSuccess = {
                navController.popBackStack("login", inclusive = false)
            })
        }
        composable("dashboard") {
            val context = androidx.compose.ui.platform.LocalContext.current
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToProfile = { navController.navigate("profile") },
                onNavigateToSearch = { navController.navigate("search") },
                onNavigateToBloodBank = {
                    val gmmIntentUri = android.net.Uri.parse("geo:0,0?q=Blood+Bank")
                    val mapIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, gmmIntentUri)
                    mapIntent.setPackage("com.google.android.apps.maps")
                    context.startActivity(mapIntent)
                },
                onNavigateToNotifications = { navController.navigate("notifications") },
                onNavigateToHistory = { navController.navigate("history") },
                onNavigateToCamps = { navController.navigate("camps") },
                onNavigateToShareStory = { navController.navigate("share_story") },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("dashboard") { inclusive = true }
                    }
                }
            )
        }
        composable("profile") {
            DonorProfileScreen(
                viewModel = viewModel,
                onBackToDashboard = {
                    navController.popBackStack()
                },
                onDeleteAccount = {
                    viewModel.deleteAccount {
                        navController.navigate("login") {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                }
            )
        }
        composable("search") {
            EmergencySearchScreen(
                viewModel = viewModel,
                onChatWithDonor = { donor ->
                    navController.navigate("chat/${donor.id}/${donor.name}")
                },
                onBackToDashboard = {
                    navController.popBackStack()
                }
            )
        }
        composable("notifications") {
            NotificationsScreen(viewModel, onBackToDashboard = {
                navController.popBackStack()
            })
        }
        composable("history") {
            DonationHistoryScreen(viewModel, onBackToDashboard = {
                navController.popBackStack()
            })
        }
        composable("camps") {
            DonationCampsScreen(viewModel, onBackToDashboard = {
                navController.popBackStack()
            })
        }
        composable("share_story") {
            MilestoneShareScreen(viewModel, onBackToDashboard = {
                navController.popBackStack()
            })
        }

        composable(
            "chat/{donorId}/{donorName}",
            arguments = listOf(
                navArgument("donorId") { type = NavType.StringType },
                navArgument("donorName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val donorId = backStackEntry.arguments?.getString("donorId") ?: ""
            val donorName = backStackEntry.arguments?.getString("donorName") ?: ""
            ChatScreen(
                donorId = donorId,
                donorName = donorName,
                viewModel = viewModel,
                onBackToSearch = { navController.popBackStack() }
            )
        }
    }
}
