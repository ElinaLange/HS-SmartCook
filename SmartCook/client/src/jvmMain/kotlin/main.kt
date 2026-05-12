package hsflensburg.smartcook.client

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.network.sockets.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.network.sockets.SocketTimeoutException
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.util.*
import java.net.UnknownHostException
import java.nio.channels.UnresolvedAddressException
import javax.net.ssl.SSLException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException

private fun HttpClientConfig<CIOEngineConfig>.commonConfig() {
    expectSuccess = false

    install(HttpTimeout) {
        requestTimeoutMillis = 180_000
        connectTimeoutMillis = 120_000
        socketTimeoutMillis  = 180_000
    }

    engine {
        requestTimeout = 120_000
        endpoint {
            connectTimeout = 120_000
            socketTimeout  = 120_000
        }
    }
    install(HttpRequestRetry) {
        maxRetries = 1
        retryOnExceptionIf { _, cause -> cause is IOException }
        retryIf { _, resp -> resp.status.value in 500..599 }
        exponentialDelay()
    }

    followRedirects = true

    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true; explicitNulls = false })
    }

    HttpResponseValidator {
        validateResponse { response ->
            val req  = response.call.request
            val ui = req.attributes.getOrNull(UiInitiated) == true
            val skip401 = req.attributes.getOrNull(SkipSessionExpired) == true

            when (response.status.value) {
                in 500..599 -> if (ui) ClientHooks.showSnackbar("Server is temporarily unavailable. Please try again later.")
                401 -> if (!skip401) {
                    ClientHooks.onSessionExpired()
                }
            }
        }
        handleResponseExceptionWithRequest { cause, request ->
            val ui = request.attributes.getOrNull(UiInitiated) == true
            when (cause) {
                is HttpRequestTimeoutException,
                is ConnectException,
                is SocketTimeoutException,
                is UnknownHostException,
                is UnresolvedAddressException,
                is SSLException,
                is NoRouteToHostException ->
                    if (ui) ClientHooks.showSnackbar("Can’t reach the server. Check your connection and try again.")
                is IOException  ->
                    if (ui) ClientHooks.showSnackbar("Network error. Please try again.")
                else -> Unit
            }
        }
    }
}

// Hintergrund-Client (keine UI-Hinweise)
actual val client: HttpClient = HttpClient(CIO) { commonConfig() }


//actual val client = HttpClient(CIO) {
//    engine {
//        requestTimeout = 30_000
//        endpoint {
//            connectTimeout = 10_000
//            socketTimeout = 30_000
//            keepAliveTime = 5_000
//            connectAttempts = 2
//        }
//    }
//
//    install(HttpTimeout) {
//        requestTimeoutMillis = 30_000
//        connectTimeoutMillis = 10_000
//        socketTimeoutMillis = 30_000
//    }
//
//    install(HttpRequestRetry) {
//        maxRetries = 1
//        retryOnExceptionIf { _, cause -> cause is java.io.IOException }
//        retryIf { _, resp -> resp.status.value in 500..599 }
//        exponentialDelay()
//    }
//
//    followRedirects = true
//
//    install(ContentNegotiation) {
//        json(Json {
//            ignoreUnknownKeys = true
//            explicitNulls = false
//        })
//    }
//
//    HttpResponseValidator {
//        validateResponse { response ->
//            val ui = response.call.request.attributes.getOrNull(UiInitiated) ?: false
//            when (response.status.value) {
//                in 500..599 -> if (ui) ClientHooks.showSnackbar(
//                    "Server is temporarily unavailable. Please try again later."
//                )
//                401 -> ClientHooks.onSessionExpired()
//            }
//        }
//        handleResponseExceptionWithRequest { cause, request ->
//            val ui = request.attributes.getOrNull(UiInitiated) ?: false
//            when (cause) {
//                is HttpRequestTimeoutException,
//                is ConnectException,
//                is SocketTimeoutException,
//                is UnknownHostException,
//                is UnresolvedAddressException,
//                is SSLException -> if (ui) {
//                    ClientHooks.showSnackbar("Can’t reach the server. Check your connection and try again.")
//                }
//                is IOException -> if (ui) {
//                    ClientHooks.showSnackbar("Network error. Please try again.")
//                }
//                else -> Unit
//            }
//        }
//    }
// }