package github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository

import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.User
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.NobelPrize

interface UserRepository {
    suspend fun getProfile(): User
    suspend fun showFavorite(): List<NobelPrize>
    suspend fun addFavourite(prize: NobelPrize): User
    suspend fun removeFavourite(prizeId: Int): User
}

