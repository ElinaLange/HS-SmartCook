package hsflensburg.smartcook.client
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.util.*

expect val client: HttpClient

val UiInitiated = AttributeKey<Boolean>("uiInitiated")

fun HttpRequestBuilder.uiInitiated() {
    attributes.put(UiInitiated, true)
}

val SkipSessionExpired = AttributeKey<Boolean>("skipSessionExpired")

fun HttpRequestBuilder.skipSessionExpired() {
    attributes.put(SkipSessionExpired, true)
}

suspend inline fun <reified T> uiGet(url: String, crossinline block: HttpRequestBuilder.() -> Unit = {}) =
    client.get(url) { uiInitiated(); block() }.body<T>()

suspend fun uiPost(url: String, block: HttpRequestBuilder.() -> Unit = {}) =
    client.post(url) { uiInitiated(); block() }

suspend fun uiPut(url: String, block: HttpRequestBuilder.() -> Unit = {}) =
    client.put(url) { uiInitiated(); block() }

suspend fun uiPatch(url: String, block: HttpRequestBuilder.() -> Unit = {}) =
    client.patch(url) { uiInitiated(); block() }

suspend fun uiDelete(url: String, block: HttpRequestBuilder.() -> Unit = {}) =
    client.delete(url) { uiInitiated(); block() }
