package github.m1xexsu.sem6_mod6_kotlinmobile.data.repository

import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.LoginResponse
import github.m1xexsu.sem6_mod6_kotlinmobile.data.remote.KtorClient
import github.m1xexsu.sem6_mod6_kotlinmobile.data.remote.TokenManager
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<String> = runCatching {
        val response: LoginResponse = KtorClient.login(username, password)

        tokenManager.saveAccessToken(response.token)
        // tokenManager.saveRefreshToken(response.refreshToken)

        KtorClient.updateAccessToken(response.token)

        response.token
    }

    override suspend fun logout() {
        tokenManager.clearTokens()
        KtorClient.clearTokens()
    }
}

