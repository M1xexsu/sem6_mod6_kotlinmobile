package github.m1xexsu.sem6_mod6_kotlinmobile.data.remote


import github.m1xexsu.sem6_mod6_kotlinmobile.data.model.RemoteNobelResponseKtor
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import io.ktor.client.plugins.HttpTimeout
import kotlinx.serialization.json.Json


object KtorClient {
    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 15000
            connectTimeoutMillis = 15000
            socketTimeoutMillis = 15000
        }
    }
    suspend fun fetchLaureates(
        limit: Int = 50,
        offset: Int = 0
    ): RemoteNobelResponseKtor {
        return client.get("https://api.nobelprize.org/2.1/nobelPrizes") {
            parameter("limit", limit)
            parameter("offset", offset)
        }.body()
    }
}