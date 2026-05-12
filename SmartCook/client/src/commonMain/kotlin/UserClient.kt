package hsflensburg.smartcook.client

import hsflensburg.smartcook.dto.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.forms.*

@Serializable
data class InviteResponse(val inviteToken: String)

class UserClient(private val baseUrl: String) {

    suspend fun getInviteToken(jwt: String): String {
        val response: HttpResponse = uiPost("$baseUrl/auth/invite") {
            bearerAuth(jwt)
            accept(ContentType.Application.Json)
            contentType(ContentType.Application.Json)
        }

        if (!response.status.isSuccess()) {
            val err = response.bodyAsText()
            throw ClientRequestException(response, err)
        }

//        val payload: InviteResponse = response.body()
//        return payload.inviteToken
        return response.body<InviteResponse>().inviteToken
    }

    suspend fun getAllUsers(token: String): List<UserDTO> =
        client.get("$baseUrl/users"){
            header(HttpHeaders.Authorization, "Bearer $token")
            accept(ContentType.Application.Json)
        }.body()


    suspend fun getUser(id: String, token : String): UserDTO =
        client.get("$baseUrl/users/$id") {
            header(HttpHeaders.Authorization, "Bearer $token")
            accept(ContentType.Application.Json)
        }.body()

    suspend fun getUserInfo(token: String): UserDTO {
        val response = client.get("$baseUrl/users/me") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        return response.body()
    }

    suspend fun getUsernameByUserId(id: String): String? =
        try {
            client.get("$baseUrl/users/$id/username") {
                accept(ContentType.Application.Json)
            }
                .body<Map<String, String>>()["username"]
        } catch (e: Exception) {
            println("Error fetching username for userId $id: ${e.message}")
            null
        }

    suspend fun updateUser(token: String, id: String, newUsername: String?, newEmail: String?, avatarUrl: String?): UserDTO {
        return uiPut("$baseUrl/users/$id") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(UpdateUserRequest(newUsername, newEmail, avatarUrl))
        }.body()
    }

    suspend fun uploadUserAvatar(
        token: String,
        fileBytes: ByteArray,
        fileName: String,
        userId: String
    ): ImageUploadResponse {
        val response = client.submitFormWithBinaryData(
            url = "$baseUrl/images/upload/user",
            formData = formData {
                append("file", fileBytes, Headers.build {
                    append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    append(HttpHeaders.ContentType, ContentType.Image.Any.toString())
                })
                append("userId", userId)
            }
        ) {
            uiInitiated()
            header(HttpHeaders.Authorization, "Bearer $token")
        }

        if (!response.status.isSuccess()) {
            val err = response.bodyAsText()
            error("Upload failed: ${response.status} → $err")
        }
        return response.body()
    }


    suspend fun updateUserRole(id: String, newRole: String, token: String) {
        val req = UpdateUserRequest(
            username = null.toString(),
            email    = null.toString()
        )
        uiPut("$baseUrl/users/$id") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(req)
        }
    }

    suspend fun deleteUser(id: String, token: String): Boolean {
        val response = uiDelete("$baseUrl/users/$id") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        return response.status == HttpStatusCode.NoContent
    }

    suspend fun changePassword(id: String, oldPassword: String, newPassword: String, token: String): HttpResponse  {
        val request = ChangePasswordRequest(
            oldPassword = oldPassword,
            newPassword = newPassword
        )
        return uiPatch("$baseUrl/users/$id/password") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }

    suspend fun getFavorites(userId: String, token: String): List<RecipeDTO> =
        client.get("$baseUrl/users/$userId/favorites") {
            header(HttpHeaders.Authorization, "Bearer $token")
            accept(ContentType.Application.Json)
        }.body()

    suspend fun addFavorite(userId: String, recipeId: String, token: String): Boolean {
        val response = uiPost("$baseUrl/users/$userId/favorites/$recipeId") {
            header(HttpHeaders.Authorization, "Bearer $token")
            accept(ContentType.Application.Json)
        }
        return response.status == HttpStatusCode.NoContent
    }

    suspend fun removeFavorite(userId: String, recipeId: String, token: String): Boolean {
        val response = uiDelete("$baseUrl/users/$userId/favorites/$recipeId") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        return response.status == HttpStatusCode.NoContent
    }

    suspend fun getMyStepNote(recipeId: String, stepId: String, token: String): StepNoteResponse? {
        val resp = client.get("$baseUrl/users/me/recipes/$recipeId/notes/$stepId") {
            header(HttpHeaders.Authorization, "Bearer $token")
            accept(ContentType.Application.Json)
        }
        return when (resp.status) {
            HttpStatusCode.OK -> resp.body()
            HttpStatusCode.NotFound -> null
            else -> error("getMyStepNote failed: ${resp.status} ${resp.bodyAsText()}")
        }
    }

    suspend fun upsertMyStepNote(recipeId: String, stepId: String, note: String, token: String): StepNoteResponse {
        val resp = uiPut("$baseUrl/users/me/recipes/$recipeId/notes/$stepId") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(mapOf("note" to note))
        }
        if (!resp.status.isSuccess()) {
            error("upsertMyStepNote failed: ${resp.status} ${resp.bodyAsText()}")
        }
        return resp.body()
    }

    suspend fun deleteMyStepNote(recipeId: String, stepId: String, token: String): Boolean {
        val resp = uiDelete("$baseUrl/users/me/recipes/$recipeId/notes/$stepId") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        return resp.status == HttpStatusCode.NoContent
    }
}