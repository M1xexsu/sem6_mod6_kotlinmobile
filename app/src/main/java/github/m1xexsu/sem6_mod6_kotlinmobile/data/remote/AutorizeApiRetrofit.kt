package github.m1xexsu.sem6_mod6_kotlinmobile.data.remote


import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.LoginRequest
import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.LoginResponse
import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.UserDto
import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.UsersResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AutorizeApiRetrofit {
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @GET("users")
    suspend fun getUsers(
        @Query("limit") limit: Int = 30,
        @Query("skip") skip: Int = 0
    ): UsersResponse

    @GET("users/{id}")
    suspend fun getUserById(
        @Path("id") id: Int
    ): UserDto
}