package github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository

interface LoginRepository {
    suspend fun login(username: String, password: String)
}

