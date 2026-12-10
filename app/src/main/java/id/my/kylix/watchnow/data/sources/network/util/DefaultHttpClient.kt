package id.my.kylix.watchnow.data.sources.network.util

import android.util.Log
import id.my.kylix.watchnow.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.contentnegotiation.ContentNegotiationConfig
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.LoggingConfig
import io.ktor.client.plugins.plugin
import io.ktor.client.request.bearerAuth
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.serialization.json.Json

fun<T : HttpClientEngineConfig> HttpClientConfig<T>.defaultRequest(
    block: DefaultRequest.DefaultRequestBuilder.() -> Unit = {}
) {
    defaultRequest {
        url(BuildConfig.TMDB_BASE_URL)
        bearerAuth(BuildConfig.TMDB_ACCESS_TOKEN)
        contentType(ContentType.Application.Json)
        block()
    }
}

fun<T : HttpClientEngineConfig> HttpClientConfig<T>.defaultLogging(
    block: LoggingConfig.() -> Unit = {}
) {
    install(Logging) {
        level = LogLevel.ALL
        logger = object : Logger {
            override fun log(message: String) {
                Log.d("HTTP Client: ", message)
            }
        }
        block()
    }
}

fun<T: HttpClientEngineConfig> HttpClientConfig<T>.defaultContentNegotiation(
    block: ContentNegotiationConfig.() -> Unit = {}
) {
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
                explicitNulls = false
            }
        )
        block()
    }
}

fun <T: HttpClientEngineConfig> HttpClientConfig<T>.defaultRetries() {
    install(HttpRequestRetry) {
        maxRetries = 5
        retryOnExceptionIf { _, throwable ->
            throwable is TimeoutCancellationException || throwable is ConnectTimeoutException || throwable is SocketTimeoutException
        }
        delayMillis { retry ->
            retry * 1000L
        }
    }
}