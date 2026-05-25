package github.m1xexsu.sem6_mod6_kotlinmobile.data.repository

import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.UserDto
import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.toDomain
import github.m1xexsu.sem6_mod6_kotlinmobile.data.remote.RetrofitClient
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.User
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.UserRepository


class UserRepositoryImpl : UserRepository {
    override suspend fun getUser(userId: Int): User {
        return try {
            val response: UserDto =
                RetrofitClient.api.getUserById(userId)
            response.toDomain()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}