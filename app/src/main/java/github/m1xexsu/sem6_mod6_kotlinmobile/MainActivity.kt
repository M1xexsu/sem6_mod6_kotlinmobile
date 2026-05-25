package github.m1xexsu.sem6_mod6_kotlinmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import github.m1xexsu.sem6_mod6_kotlinmobile.data.preferences.TokenManager
import github.m1xexsu.sem6_mod6_kotlinmobile.data.remote.RetrofitClient
import github.m1xexsu.sem6_mod6_kotlinmobile.data.repository.LoginRepositoryImpl
import github.m1xexsu.sem6_mod6_kotlinmobile.data.repository.LogoutRepositoryImpl
import github.m1xexsu.sem6_mod6_kotlinmobile.data.repository.UserRepositoryImpl
import github.m1xexsu.sem6_mod6_kotlinmobile.data.repository.UsersRepositoryImpl
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.UsersRepositoryUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.LoginUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.LogoutUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.UserRepositoryUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.navigation.Navigation
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.viewmodel.LoginViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        RetrofitClient.init(applicationContext)
        val tokenManager = TokenManager(applicationContext)
        val usersUseCase = UsersRepositoryUseCase(UsersRepositoryImpl())
        val userUseCase = UserRepositoryUseCase(UserRepositoryImpl())
        val loginUseCase = LoginUseCase(LoginRepositoryImpl(tokenManager))
        val logoutUseCase = LogoutUseCase(LogoutRepositoryImpl(tokenManager))
        val vm = LoginViewModel(usersUseCase, loginUseCase, logoutUseCase, userUseCase)
        setContent {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                Navigation(
                    navController = rememberNavController(),
                    modifier = Modifier.padding(innerPadding),
                    vm = vm
                )
            }
        }
    }
}