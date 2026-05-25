package github.m1xexsu.sem6_mod6_kotlinmobile.domain.model


data class User(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val username: String,
    val email: String,
    val image: String?,
    val age: Int?,
)

