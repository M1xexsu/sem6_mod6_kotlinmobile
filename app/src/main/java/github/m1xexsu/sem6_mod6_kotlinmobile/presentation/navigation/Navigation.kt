package github.m1xexsu.sem6_mod6_kotlinmobile.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.screen.LoginScreen
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.screen.UserDetailScreen
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.screen.UsersListScreen
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.viewmodel.LoginViewModel



sealed class Screen(val route: String) {
    data object LoginScreen : Screen("login")
    data object UsersListScreen : Screen("users")
    data object UserDetailScreen : Screen("user_detail/{userId}") {
        fun createRoute(userId: Int) = "user_detail/$userId"
    }
}


@Composable
fun Navigation(navController: NavHostController, modifier: Modifier = Modifier, vm: LoginViewModel = viewModel()) {
    NavHost(navController = navController, startDestination = "login") {
        composable(Screen.LoginScreen.route) {
            LoginScreen(modifier = modifier, navHostController = navController, viewModel = vm)
        }
        composable(Screen.UsersListScreen.route) {
            UsersListScreen(
                modifier = modifier,
                navHostController = navController,
                viewModel = vm
            )
        }
        composable(Screen. UserDetailScreen.route,
            arguments = listOf(navArgument("userId") { type = NavType.IntType }))
        { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId")
            vm.loadUser(userId!!)
            UserDetailScreen(
                modifier = modifier,
                navHostController = navController,
                viewModel = vm
            )
        }
    }
}

