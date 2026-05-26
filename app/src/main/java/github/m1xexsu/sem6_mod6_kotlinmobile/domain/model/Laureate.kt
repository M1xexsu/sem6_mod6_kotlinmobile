package github.m1xexsu.sem6_mod6_kotlinmobile.domain.model

data class Laureate(
    val id: Int,
    val fullName: String,
    val portion: String,
    val motivation: String,
    val portraitUrl: String?
)