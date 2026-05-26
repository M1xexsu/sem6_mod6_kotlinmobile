package github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.NobelPrize

interface NobelPrizeRepository {
    suspend fun filterNobelPrize(nobelPrizeYear: Int?, nobelPrizeCategory: String?): List<NobelPrize>
}

