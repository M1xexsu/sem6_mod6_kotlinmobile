package github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.User

interface UsersRepository {
    suspend fun getUsers(): List<User>
}


