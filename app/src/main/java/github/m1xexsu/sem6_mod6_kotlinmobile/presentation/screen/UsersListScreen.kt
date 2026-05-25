package github.m1xexsu.sem6_mod6_kotlinmobile.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.navigation.Screen
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.component.UserCard
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersListScreen(
    modifier: Modifier = Modifier,
    navHostController: NavHostController,
    viewModel: LoginViewModel = viewModel()
) {
    val users = viewModel.users.collectAsState().value
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Пользователи") },
                actions = {
                            IconButton(
                                onClick = {
                                    viewModel.logoutAndNavigateToLogin()
                                }
                            ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(users) { user ->
                UserCard(
                    user = user,
                    onClick = {
                        navHostController.navigate(Screen.UserDetailScreen.createRoute(user.id))
                    }
                )
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.navigation.collectLatest { route ->
            navHostController.navigate(route) {
                popUpTo(Screen.UsersListScreen.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }
}