package github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.User
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.UserRepository

class RemoveFavouriteUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(prizeId: Int): User {
        return repository.removeFavourite(prizeId)
    }
}

