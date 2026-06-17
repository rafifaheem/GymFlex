package com.example.gymmembership.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gymmembership.ui.screen.*
import com.example.gymmembership.viewmodel.GymViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Home : Screen("home")
    object AddMember : Screen("add_member")
    object MemberCard : Screen("member_card/{memberId}") {
        fun createRoute(id: Int) = "member_card/$id"
    }
    object MemberOnly : Screen("member_only/{memberId}") {
        fun createRoute(id: Int) = "member_only/$id"
    }
    object Session : Screen("session/{memberId}") {
        fun createRoute(id: Int) = "session/$id"
    }
    object SessionHistory : Screen("session_history/{memberId}") {
        fun createRoute(id: Int) = "session_history/$id"
    }
    object EditProfile : Screen("edit_profile")
    object RenewMember : Screen("renew_member/{memberId}") {
        fun createRoute(id: Int) = "renew_member/$id"
    }
    object QrCheckIn : Screen("qr_checkin/{memberId}") {
        fun createRoute(id: Int) = "qr_checkin/$id"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: GymViewModel = viewModel()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(onFinish = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = viewModel,
                onLoginAdmin = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onLoginMember = { memberId ->
                    navController.navigate(Screen.MemberOnly.createRoute(memberId)) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onAddMember = { navController.navigate(Screen.AddMember.route) },
                onMemberClick = { id -> navController.navigate(Screen.MemberCard.createRoute(id)) },
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AddMember.route) {
            AddMemberScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Admin: lihat kartu member
        composable(
            route = Screen.MemberCard.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStack ->
            val memberId = backStack.arguments?.getInt("memberId") ?: return@composable
            MemberCardScreen(
                memberId = memberId,
                viewModel = viewModel,
                onCheckIn = { navController.navigate(Screen.Session.createRoute(memberId)) },
                onHistory = { navController.navigate(Screen.SessionHistory.createRoute(memberId)) },
                onRenew = { navController.navigate(Screen.RenewMember.createRoute(memberId)) },
                onBack = { navController.popBackStack() }
            )
        }

        // Member: halaman kartu sendiri
        composable(
            route = Screen.MemberOnly.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStack ->
            val memberId = backStack.arguments?.getInt("memberId") ?: return@composable
            MemberCardScreen(
                memberId = memberId,
                viewModel = viewModel,
                onCheckIn = {},
                onHistory = { navController.navigate(Screen.SessionHistory.createRoute(memberId)) },
                onEditProfile = { navController.navigate(Screen.EditProfile.route) },
                onQrCheckIn = { navController.navigate(Screen.QrCheckIn.createRoute(memberId)) },
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.MemberOnly.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.EditProfile.route) {
            EditProfileScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.QrCheckIn.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStack ->
            val memberId = backStack.arguments?.getInt("memberId") ?: return@composable
            QrCheckInScreen(
                memberId = memberId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Perpanjang membership
        composable(
            route = Screen.RenewMember.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStack ->
            val memberId = backStack.arguments?.getInt("memberId") ?: return@composable
            RenewMemberScreen(
                memberId = memberId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Session.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStack ->
            val memberId = backStack.arguments?.getInt("memberId") ?: return@composable
            SessionScreen(
                memberId = memberId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.SessionHistory.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStack ->
            val memberId = backStack.arguments?.getInt("memberId") ?: return@composable
            SessionHistoryScreen(
                memberId = memberId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
