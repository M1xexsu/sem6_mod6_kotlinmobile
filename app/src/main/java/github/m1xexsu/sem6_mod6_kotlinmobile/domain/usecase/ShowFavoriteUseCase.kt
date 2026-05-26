package github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.NobelPrize
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.UserRepository

class ShowFavoriteUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(): List<NobelPrize> {
        return repository.showFavorite()
    }
}

