package github.m1xexsu.sem6_mod6_kotlinmobile.data.model


import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.NobelPrize
import kotlinx.serialization.Serializable

@Serializable
data class NobelPrizeDto(
    val id: Int,
    val year: Int,
    val category: String,
    val laureates: List<LaureateDto> = emptyList()
)


fun NobelPrizeDto.toDomain(): NobelPrize = NobelPrize(
    id = id,
    year = year,
    category = category,
    laureates = laureates.map { it.toDomain() }
)


