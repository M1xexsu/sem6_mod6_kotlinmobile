package github.m1xexsu.sem6_mod6_kotlinmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.navigation.Navigation
import androidx.navigation.compose.rememberNavController
import github.m1xexsu.sem6_mod6_kotlinmobile.data.repository.KtorNobelPrizeRepositoryImpl
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.NobelPrizeUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.viewmodel.LaureateViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val filterUseCase = NobelPrizeUseCase(KtorNobelPrizeRepositoryImpl())
        val vm = LaureateViewModel(filterUseCase)
        enableEdgeToEdge()
        setContent {
                Navigation(navController = rememberNavController(), viewModel = vm)
        }
    }
}