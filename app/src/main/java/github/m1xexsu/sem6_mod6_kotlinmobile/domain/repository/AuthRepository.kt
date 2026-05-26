package github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<String>
    suspend fun logout()
}