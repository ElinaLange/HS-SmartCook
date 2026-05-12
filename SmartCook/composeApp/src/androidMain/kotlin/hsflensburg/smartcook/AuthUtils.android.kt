import android.content.Context
import android.util.Log
import com.auth0.jwt.JWT
import io.ktor.util.*
import org.json.JSONObject
import android.util.Base64

private const val PREFS = "app_prefs"
private const val KEY_TOKEN = "auth_token"

actual fun decodeBase64Url(input: String): ByteArray =
    Base64.decode(input, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)

actual fun clearToken(context: Any) {
    val ctx = context as Context
    ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().remove(KEY_TOKEN).apply()
}

actual fun saveToken(context: Any, token: String) {
    val sharedPreferences = (context as Context).getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    sharedPreferences.edit().putString(KEY_TOKEN, token).apply()
}

actual fun getToken(context: Any): String? {
    val sharedPreferences = (context as Context).getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val token = sharedPreferences.getString(KEY_TOKEN, null)?.trim()
    return if (token.isNullOrEmpty()) {
        println("Token is empty or null.")
        null
    } else {
        println("Token read successfully: $token")
        token
    }
}

actual fun getRoleFromToken(context: Any): String? {
    val sharedPreferences = (context as Context).getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val token = sharedPreferences.getString(KEY_TOKEN, null) ?: return null

    return try {
        val payload = token.split(".")[1].decodeBase64String()
        val json = JSONObject(payload)
        json.getString("role")
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

actual fun extractUserUUID(context: Any): String? {
    val token = getToken(context)
    return try {
        if (token != null) {
            val jwt = JWT.decode(token)
            jwt.getClaim("uuid").asString().also {
                Log.d("AuthUtils", "Extracted UUID: $it")
            }
        } else {
            Log.d("AuthUtils", "No token found.")
            null
        }
    } catch (e: Exception) {
        Log.e("AuthUtils", "Error decoding token: ${e.message}")
        null
    }
}

actual fun getUsernameFromToken(context: Any): String? {
    val sharedPreferences = (context as Context).getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val token = sharedPreferences.getString(KEY_TOKEN, null) ?: return null

    return try {
        val payload = token.split(".")[1].decodeBase64String()
        val json = JSONObject(payload)
        json.getString("username")
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}