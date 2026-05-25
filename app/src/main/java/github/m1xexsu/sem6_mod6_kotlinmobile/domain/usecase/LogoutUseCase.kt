package github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.LogoutRepository

class LogoutUseCase(private val repository: LogoutRepository) {
    suspend operator fun invoke() {
        return repository.logout()
    }
}

