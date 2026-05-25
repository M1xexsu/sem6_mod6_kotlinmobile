package github.m1xexsu.sem6_mod6_kotlinmobile.domain.model


data class NobelPrize(
    val id: String,
    val year: String,
    val category: String,
    val laureates: List<Laureate>
)


data class Laureate(
    val id: String,
    val fullName: String,
    val portion: String,
    val motivation: String,
    val portraitUrl: String?
)