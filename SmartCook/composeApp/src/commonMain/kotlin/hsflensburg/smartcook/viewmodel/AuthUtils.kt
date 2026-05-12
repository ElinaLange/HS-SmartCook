import io.ktor.util.date.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

expect fun decodeBase64Url(input: String): ByteArray
expect fun clearToken(context: Any)
expect fun saveToken(context: Any, token: String)
expect fun getToken(context: Any): String?
expect fun getRoleFromToken(context: Any): String?
expect fun extractUserUUID(context: Any): String?
expect fun getUsernameFromToken(context: Any): String?

object JwtCommon {
    private val json = Json { ignoreUnknownKeys = true }

    fun expSeconds(token: String): Long? = runCatching {
        val parts = token.split(".")
        if (parts.size != 3) return null
        val payload = parts[1]
        val text = decodeBase64Url(payload).decodeToString()
        val obj = json.parseToJsonElement(text).jsonObject
        obj["exp"]?.jsonPrimitive?.longOrNull
    }.getOrNull()

    /** True, wenn Token abgelaufen ist (mit kleiner Uhr-Drift). */
    fun isExpired(token: String, skewSeconds: Long = 60L): Boolean {
        val exp = expSeconds(token) ?: return true
        val now = getTimeMillis() / 1000
        return now >= (exp - skewSeconds)
    }
}