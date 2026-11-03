package velocorner.weather.service

import io.ktor.client.*
import io.ktor.client.engine.java.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory
import velocorner.weather.model.CountryFeedResponse

object CountryFeed {

    private val json = Json { ignoreUnknownKeys = true }
    private val logger = LoggerFactory.getLogger(this.javaClass)

    suspend fun country(ip: String): CountryFeedResponse {
        HttpClient(Java).use {
            val response = it.get("https://api.country.is/$ip?fields=city,subdivision,postal")
            val payload = response.bodyAsText()
            return runCatching { json.decodeFromString<CountryFeedResponse>(payload) }
                .onFailure {
                    logger.error(
                        "Failed to decode country response; status={}, payload={}; using default location",
                        response.status, payload, it
                    )
                }
                .getOrDefault(
                    CountryFeedResponse(ip, "CH", "Bern", "BE", "3000")
                )
        }
    }
}
