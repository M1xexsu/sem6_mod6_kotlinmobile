package github.m1xexsu.sem6_mod6_kotlinmobile.data.repository

import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.toDomainList
import github.m1xexsu.sem6_mod6_kotlinmobile.data.remote.KtorClient
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.NobelPrize
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.NobelPrizeRepository


class KtorNobelPrizeRepositoryImpl : NobelPrizeRepository {
    override suspend fun filterNobelPrize(
        nobelPrizeYear: Int?,
        nobelPrizeCategory: String?
    ): List<NobelPrize> {
        return try {
            val response = KtorClient.fetchLaureates()
            val all = response.toDomainList()
            all.filter { p ->
                val yearMatch = nobelPrizeYear?.let { y -> p.year == y.toString() } ?: true
                val catMatch = nobelPrizeCategory?.let { c -> c.isBlank() || p.category.equals(c, ignoreCase = true) } ?: true
                yearMatch && catMatch
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
