package github.m1xexsu.sem6_mod6_kotlinmobile.data.model

import kotlinx.serialization.Serializable


@Serializable
data class LoginResponse(
    val token: String
)