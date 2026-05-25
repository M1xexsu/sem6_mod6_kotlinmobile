package github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.User
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.UsersRepository

class UsersRepositoryUseCase(private val repository: UsersRepository) {
    suspend operator fun invoke(): List<User> {
        return repository.getUsers()
    }
}



