import java.io.File
import io.ktor.util.decodeBase64String
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import com.auth0.jwt.JWT
import java.util.prefs.Preferences
import java.util.Base64

private val json = Json { ignoreUnknownKeys = true }

private val TOKEN_FILE = File("app_prefs.txt")
private val prefs: Preferences = Preferences.userRoot().node("smartcook_auth")

actual fun decodeBase64Url(input: String): ByteArray =
    Base64.getUrlDecoder().decode(input)

actual fun clearToken(context: Any) {
    try {
        if (TOKEN_FILE.exists()) {
            if (!TOKEN_FILE.delete()) {
                TOKEN_FILE.writeText("")
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        runCatching { TOKEN_FILE.writeText("") }
    }
}

actual fun saveToken(context: Any, token: String) {
    try {
        TOKEN_FILE.writeText(token)
        println("Token saved successfully.")
    } catch (e: Exception) {
        println("Error saving token: ${e.message}")
        e.printStackTrace()
    }
}

actual fun getToken(context: Any): String? {
    return if (TOKEN_FILE.exists()) {
        val token = TOKEN_FILE.readText().trim()
        if (token.isBlank()) {
            println("Token is empty or blank.")
            null
        } else {
            println("Token read successfully: $token")
            token
        }
    } else {
        println("File does not exist.")
        null
    }
}

actual fun getRoleFromToken(context: Any): String? {
    if (!TOKEN_FILE.exists()) return null

    val token = TOKEN_FILE.readText().trim()
    return try {
        val payload = token.split(".")[1].decodeBase64String()
        val json = Json.parseToJsonElement(payload).jsonObject
        json["role"]?.jsonPrimitive?.content
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

actual fun extractUserUUID(context: Any): String? {
    if (!TOKEN_FILE.exists()) return null

    val token = TOKEN_FILE.readText().trim()
    return try {
        val jwt = JWT.decode(token)
        jwt.getClaim("uuid").asString()
    } catch (e: Exception) {
        println("Error decoding token: ${e.message}")
        null
    }
}

actual fun getUsernameFromToken(context: Any): String? {
    if (!TOKEN_FILE.exists()) return null

    val token = TOKEN_FILE.readText().trim()
    return try {
        val payload = token.split(".")[1].decodeBase64String()
        val json = Json.parseToJsonElement(payload).jsonObject
        json["username"]?.jsonPrimitive?.content
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}