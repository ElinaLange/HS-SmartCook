package hsflensburg.smartcook.client

import hsflensburg.smartcook.dto.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.Serializable

class RecipesClient ( private val baseUrl: String){

    suspend fun getAllRecipes(token: String): List<RecipeDTO> {
        val response = client.get("$baseUrl/recipes") {
            header(HttpHeaders.Authorization, "Bearer $token")
            accept(ContentType.Application.Json)
        }
        return if (response.status.isSuccess()) response.body() else {
            val text = response.bodyAsText()
            error("Error ${response.status}: $text")
        }
    }

    suspend fun getRecipeById(
        token: String,
        id: String
    ): RecipeDTO {
        val response = client.get("$baseUrl/recipes/$id") {
            header(HttpHeaders.Authorization, "Bearer $token")
            accept(ContentType.Application.Json)
        }
        return if (response.status.isSuccess()) response.body() else {
            val body = response.bodyAsText()
            error("Error ${response.status}: $body")
        }
    }

    suspend fun fetchRecipe(token: String, url: String): CreateRecipeRequest {
        val response = uiPost("$baseUrl/openai/fetch") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(mapOf("url" to url))
        }
        val responseText = response.bodyAsText()
        return if (response.status.isSuccess()) {
            try {
                response.body()
            } catch (e: Exception) {
                println("<<< fetchRecipe deserialization error:\n${e.message}")
                error("Deserialization failed: ${e.message}")
            }
        } else {
            println("<<< fetchRecipe error-body:\n$responseText")
            error("Error fetching recipe: ${response.status}")
        }
    }

    suspend fun createRecipe(
        token: String,
        title: String,
        description: String,
        authorId: String,
        imageUrl: String? = null,
        tags: Set<String> = emptySet(),
        instructionsText: String? = null,
        instructionsUrl: String? = null,
        ingredients: List<RecipeIngredientRequest> = emptyList(),
        stepActions: List<StepActionRequest> = emptyList()
    ): RecipeDTO {
        val createReq = CreateRecipeRequest(
            title            = title,
            description      = description,
            imageUrl         = imageUrl,
            tags             = tags,
            authorId         = authorId,
            instructionsText = instructionsText,
            instructionsUrl  = instructionsUrl,
            ingredients      = ingredients,
            stepActions      = stepActions
        )
        val resp = uiPost("$baseUrl/recipes") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(createReq)
        }

        println("<<< createRecipe: HTTP ${resp.status}")
        val created: RecipeDTO = if (resp.status.isSuccess()) {
            resp.body()
        } else {
            val errorBody = resp.bodyAsText()
            println("<<< createRecipe error-body:\n$errorBody")
            error("Error ${resp.status}: $errorBody")
        }

        println("<<< createRecipe: Parsed = $created")
        return created
    }

    suspend fun uploadRecipeImage(
        token: String,
        fileBytes: ByteArray,
        fileName: String,
        recipeId: String
    ): ImageUploadResponse {
        val response = client.submitFormWithBinaryData(
            url = "$baseUrl/images/upload/recipe",
            formData = formData {
                append("file", fileBytes, Headers.build {
                    append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    append(HttpHeaders.ContentType, ContentType.Image.Any.toString())
                })
                append("recipeId", recipeId)
            }
        ) {
            uiInitiated()
            header(HttpHeaders.Authorization, "Bearer $token")
        }

        if (!response.status.isSuccess()) throw ServerResponseException(response, "Upload failed (${response.status})")
//        if (!response.status.isSuccess()) {
//            val err = response.bodyAsText()
//            error("Upload failed: ${response.status} → $err")
//        }
        return response.body()
    }

    suspend fun updateRecipe(
        id: String,
        token: String,
        title: String,
        description: String,
        imageUrl: String? = null,
        tags: Set<String> = emptySet(),
        instructionsText: String? = null,
        instructionsUrl: String? = null,
        ingredients: List<RecipeIngredientRequest> = emptyList(),
        stepActions: List<StepActionRequest> = emptyList()
    ): RecipeDTO? {
        val updateReq = UpdateRecipeRequest(
            title            = title,
            description      = description,
            imageUrl         = imageUrl,
            tags             = tags,
            instructionsText = instructionsText,
            instructionsUrl  = instructionsUrl,
            ingredients      = ingredients,
            stepActions      = stepActions,

        )

        val response = uiPut("$baseUrl/recipes/$id") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(updateReq)
        }

        return if (response.status == HttpStatusCode.OK) {
            response.body<RecipeDTO>()
        } else {
            val errorBody = response.bodyAsText()
            println("Failed to update recipe. Status: ${response.status}, Error: $errorBody")
            null
        }
    }


    suspend fun deleteRecipe(id: String, token: String): Boolean {
        val response = uiDelete("$baseUrl/recipes/$id") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        println("Response Status: ${response.status}")
        return response.status == HttpStatusCode.OK || response.status == HttpStatusCode.NoContent
    }

    @Serializable
    data class RecipeCustomRequest(
        val keyword: String,
        val recipe: CreateRecipeRequest,
    )


    suspend fun modifyWithAi(recipe: CreateRecipeRequest, keyword: String, token: String): CreateRecipeRequest {
        val request = RecipeCustomRequest(
            keyword = keyword,
            recipe = recipe
        )

        val response = uiPost("$baseUrl/openai/custom") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(request)
        }

        println("<<< modifyWithAi: HTTP ${response.status}")

        val responseText = response.bodyAsText()
        println("<<< modifyWithAi raw body:\n$responseText")

        return if (response.status.isSuccess()) {
            try {
                response.body()
            } catch (e: Exception) {
                println("<<< modifyWithAi deserialization error:\n${e.message}")
                error("Deserialization failed: ${e.message}")
            }
        } else {
            println("<<< modifyWithAi error-body:\n$responseText")
            error("Error fetching recipe: ${response.status}")
        }
    }

}