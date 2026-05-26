package github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.NobelPrize
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.User
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.UserRepository

class AddFavouriteUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(prize: NobelPrize): User {
        return repository.addFavourite(prize)
    }
}

