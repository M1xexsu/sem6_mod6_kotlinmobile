package github.m1xexsu.sem6_mod6_kotlinmobile.domain.model


data class NobelPrize(
    val id: Int,
    val year: Int,
    val category: String,
    val laureates: List<Laureate>
)



