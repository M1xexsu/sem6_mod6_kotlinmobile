package github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.User
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.UserRepository


class UserRepositoryUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(userId: Int): User {
        return repository.getUser(userId)
    }
}
