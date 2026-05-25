package github.m1xexsu.sem6_mod6_kotlinmobile.data.repository

import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.LoginRequest
import github.m1xexsu.sem6_mod6_kotlinmobile.data.preferences.TokenManager
import github.m1xexsu.sem6_mod6_kotlinmobile.data.remote.RetrofitClient
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.LoginRepository

class LoginRepositoryImpl(private val tokenManager: TokenManager) : LoginRepository {
    override suspend fun login(username: String, password: String) {

        val response = RetrofitClient.api.login(
            LoginRequest(username = username, password = password)
        )

        tokenManager.saveAccessToken(response.accessToken)
        tokenManager.saveRefreshToken(response.refreshToken)
    }
}

