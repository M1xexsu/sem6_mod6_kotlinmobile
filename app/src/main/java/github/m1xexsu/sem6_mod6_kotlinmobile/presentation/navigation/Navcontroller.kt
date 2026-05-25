package github.m1xexsu.sem6_mod6_kotlinmobile.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.screen.DetailScreen
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.viewmodel.LaureateViewModel
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.screen.AllScreen

sealed class Screen(val route: String) {
    data object PhotoListScreen : Screen("photo_list")
    data object PhotoDetailScreen : Screen("photo_detail/{itemId}") {
        fun createRoute(itemId: Int) = "photo_detail/$itemId"
    }
}

@Composable
fun Navigation(navController: NavHostController = rememberNavController(), viewModel: LaureateViewModel) {
    NavHost(navController, startDestination = Screen.PhotoListScreen.route) {
        composable(Screen.PhotoListScreen.route) {
            AllScreen(navHostController = navController, viewModel = viewModel)
        }
        composable(
            Screen.PhotoDetailScreen.route,
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId")
            val prizes = viewModel.laureates.collectAsState().value
            val item = itemId?.let { id -> prizes.find { it.id.hashCode() == id } }
            if (item != null) {
                DetailScreen(navHostController = navController, viewModel = viewModel, item = item)
            }
        }
    }
}