package hsflensburg.smartcook.client

import io.ktor.client.*
import io.ktor.client.engine.js.Js
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpResponseValidator

// JS-Engine für Ktor
actual val client = HttpClient(Js) {
    followRedirects = true
    install(ContentNegotiation) {
        json(kotlinx.serialization.json.Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        })
    }

    HttpResponseValidator {
        validateResponse { response ->
            when (response.status.value) {
                in 500..599 -> ClientHooks.showSnackbar(
                    "Server is temporarily unavailable. Please try again later."
                )
                401 -> ClientHooks.onSessionExpired()
            }
        }
        handleResponseExceptionWithRequest { cause, _ ->
            val msg = cause.message?.lowercase() ?: ""
            if (cause is HttpRequestTimeoutException ||
                msg.contains("failed to fetch") ||
                msg.contains("networkerror") ||
                msg.contains("load failed") ||
                msg.contains("is not allowed by access-control") // CORS/Netzwerk
            ) {
                ClientHooks.showSnackbar(
                    "Can’t reach the server. Check your connection and try again."
                )
            }
        }
    }
}
