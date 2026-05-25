package github.m1xexsu.sem6_mod6_kotlinmobile.data.repository

import github.m1xexsu.sem6_mod6_kotlinmobile.data.preferences.TokenManager
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.LogoutRepository

class LogoutRepositoryImpl(private val tokenManager: TokenManager) : LogoutRepository {
    override suspend fun logout() {
        tokenManager.clearTokens()
    }
}

