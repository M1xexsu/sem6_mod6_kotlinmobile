package github.m1xexsu.sem6_mod6_kotlinmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import github.m1xexsu.sem6_mod6_kotlinmobile.data.remote.TokenManager
import github.m1xexsu.sem6_mod6_kotlinmobile.data.repository.AuthRepositoryImpl
import github.m1xexsu.sem6_mod6_kotlinmobile.data.repository.UserRepositoryImpl
import androidx.navigation.compose.rememberNavController
import github.m1xexsu.sem6_mod6_kotlinmobile.data.repository.KtorNobelPrizeRepositoryImpl
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.AddFavouriteUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.FilterNobelPrizeUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.GetProfileUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.RemoveFavouriteUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.ShowFavoriteUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.navigation.Navigation
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.viewmodel.LaureateViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val filterUseCase = FilterNobelPrizeUseCase(KtorNobelPrizeRepositoryImpl())
        val authRepository = AuthRepositoryImpl(TokenManager(applicationContext))
        val userRepository = UserRepositoryImpl()
        val addFavouriteUseCase = AddFavouriteUseCase(userRepository)
        val removeFavouriteUseCase = RemoveFavouriteUseCase(userRepository)
        val getProfileUseCase = GetProfileUseCase(userRepository)
        val showFavoriteUseCase = ShowFavoriteUseCase(userRepository)
        val vm = LaureateViewModel(
            filterUseCase,
            authRepository,
            addFavouriteUseCase,
            removeFavouriteUseCase,
            getProfileUseCase,
            showFavoriteUseCase
        )
        enableEdgeToEdge()
        setContent {
            Navigation(navController = rememberNavController(), viewModel = vm)
        }
    }
}
