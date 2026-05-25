package github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.LoginRepository

class LoginUseCase(private val repository: LoginRepository) {
    suspend operator fun invoke(username: String, password: String) {
        return repository.login(username, password)
    }
}

