package github.m1xexsu.sem6_mod6_kotlinmobile.data.repository

import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.toDomain
import github.m1xexsu.sem6_mod6_kotlinmobile.data.remote.KtorClient
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.NobelPrize
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.User
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.UserRepository

class UserRepositoryImpl : UserRepository {
    override suspend fun getProfile(): User {
        return KtorClient.getProfile().toDomain()
    }

    override suspend fun showFavorite(): List<NobelPrize> {
        return KtorClient.getFavoritePrizes().map { it.toDomain() }
    }

    override suspend fun addFavourite(prize: NobelPrize): User {
        KtorClient.addPrize(prize.id)
        return getProfile()
    }

    override suspend fun removeFavourite(prizeId: Int): User {
        KtorClient.deletePrize(prizeId)
        return getProfile()
    }



}

