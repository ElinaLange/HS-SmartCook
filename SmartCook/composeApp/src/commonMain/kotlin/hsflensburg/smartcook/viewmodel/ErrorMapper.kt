package hsflensburg.smartcook.viewmodel

import io.ktor.client.plugins.*
import io.ktor.network.sockets.*
import io.ktor.util.network.*
import io.ktor.utils.io.*
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

object ErrorMapper {
    fun toUserMessage(t: Throwable): String = when (t) {

        is CancellationException -> ""

        is ClientRequestException -> {
            val code = t.response.status.value
            when (code) {
                400 -> "Invalid request (400). Please check the link and try again."
                401, 403 -> "You’re not signed in or your session is invalid."
                404 -> "The recipe or page could not be found (404)."
                409 -> "Conflict (409). Please try again."
                413 -> "The request was too large (413)."
                else -> "Request failed ($code). Please try again."
            }
        }

        is ServerResponseException -> {
            val code = t.response.status.value
            "Server error ($code). Please try again later."
        }

        is SocketTimeoutException, is HttpRequestTimeoutException ->
            "Connection timed out. Please try again later."

        is UnknownHostException, is UnresolvedAddressException ->
            "No internet or the address could not be resolved. Please check Wi-Fi/mobile data."

        is ConnectException ->
            "Could not connect to the server. Please check your internet connection."


        is SSLException ->
            "Secure connection failed. Please try again later."

        is IOException ->
            "Network error. Please check your connection and try again."

        is SerializationException ->
            "Could not read the server response. Please try another link."

        else -> t.message?.takeIf { it.isNotBlank() } ?: "Unexpected error. Please try again later."
    }
}