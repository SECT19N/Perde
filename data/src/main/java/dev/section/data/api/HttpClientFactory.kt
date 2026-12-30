package dev.section.data.api

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import timber.log.Timber

/** Creates an HTTP client with JSON support and logging through Timber. */
internal fun createHttpClient(): HttpClient = HttpClient(OkHttp) {
    setUp()
    install(Logging) {
        level = LogLevel.HEADERS
        logger = object : Logger {
            override fun log(message: String) {
                Timber.tag("Http").d("%s", message)
            }
        }
        sanitizeHeader { it == HttpHeaders.Authorization || it == HttpHeaders.Cookie || it == HttpHeaders.SetCookie }
    }
}

/** Reads snake_case JSON, and treats error responses as failures. */
@OptIn(ExperimentalSerializationApi::class)
internal fun HttpClientConfig<*>.setUp() {
    expectSuccess = true
    install(HttpTimeout) { requestTimeoutMillis = 20_000 }
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
                namingStrategy = JsonNamingStrategy.SnakeCase
            },
        )
    }
}
