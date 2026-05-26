package github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.NobelPrize
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.NobelPrizeRepository
class FilterNobelPrizeUseCase(private val repository: NobelPrizeRepository) {
    suspend operator fun invoke(nobelPrizeYear: Int?, nobelPrizeCategory: String?): List<NobelPrize> {
        return repository.filterNobelPrize(nobelPrizeYear, nobelPrizeCategory)
    }
}


