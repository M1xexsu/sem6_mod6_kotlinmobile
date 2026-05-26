package github.m1xexsu.sem6_mod6_kotlinmobile.domain.model


data class User(
    val id: Int,
    val username: String,
    val gender: String,
    val age: Int,
    val favoritePrizes: List<NobelPrize>
)