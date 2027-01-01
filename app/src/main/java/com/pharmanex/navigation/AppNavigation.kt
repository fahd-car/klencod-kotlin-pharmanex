package com.pharmanex.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pharmanex.data.FirebaseRepository
import com.pharmanex.ui.*

object Routes {
    const val HOME = "home"
    const val DRUGS = "drugs"
    const val GROUPS = "groups"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val DETAILS = "details/{drugId}"
    fun details(drugId: String) = "details/$drugId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val repo = remember { FirebaseRepository(context) }

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                repository = repo,
                onOpenDrugs = { navController.navigate(Routes.DRUGS) },
                onOpenGroups = { navController.navigate(Routes.GROUPS) }
            )
        }
        composable(Routes.DRUGS) {
            DrugScreen(
                repository = repo,
                onOpenDetails = { drugId -> navController.navigate(Routes.details(drugId)) },
                onBackToHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }
        composable(Routes.GROUPS) {
            GroupsScreen(
                repository = repo,
                onOpenDetails = { drugId -> navController.navigate(Routes.details(drugId)) },
                onBackToHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }
        composable(Routes.FAVORITES) {
            FavoritesScreen(
                repository = repo,
                favoriteIds = emptySet(),
                onOpenDetails = { drugId -> navController.navigate(Routes.details(drugId)) },
                onBackToHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                repository = repo,
                onBackToHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }
        composable(
            route = Routes.DETAILS,
            arguments = listOf(navArgument("drugId") { type = NavType.StringType })
        ) { backStackEntry ->
            val drugId = backStackEntry.arguments?.getString("drugId").orEmpty()
            DrugDetailsScreen(
                repository = repo,
                drugId = drugId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
