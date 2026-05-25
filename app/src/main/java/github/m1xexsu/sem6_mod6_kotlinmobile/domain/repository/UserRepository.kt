package github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.User

interface UserRepository {
    suspend fun getUser(userId: Int): User
}