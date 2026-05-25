package github.m1xexsu.sem6_mod6_kotlinmobile.data.repository

import github.m1xexsu.sem6_mod6_kotlinmobile.data.remote.RetrofitClient
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.User
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.UsersRepository
import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.toDomain


class UsersRepositoryImpl : UsersRepository {
    override suspend fun getUsers(): List<User> {
        return try {
            val body = RetrofitClient.api.getUsers()
            body.users.map { it.toDomain() }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}


