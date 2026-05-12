package hsflensburg.smartcook.client

import hsflensburg.smartcook.dto.*
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

class SmartCookClient(
    private val baseUrl: String,
    private val httpClient: HttpClient
) {
    suspend fun register(req: RegisterRequest): String =
        httpClient.post("$baseUrl/api/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body()

    suspend fun login(req: LoginRequest): JwtResponse =
        httpClient.post("$baseUrl/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body()

    suspend fun fetchRecipe(url: String): CreateRecipeRequest =
        httpClient.post("$baseUrl/api/openai/fetch") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("url" to url))
        }.body()

    suspend fun createRecipe(dto: CreateRecipeRequest): RecipeDTO {
        println(">>> createRecipe: URL   = $baseUrl/api/recipes")
        println(">>> createRecipe: Payload = $dto")
        // Du kannst den Header hier auch noch extra ausgeben:
        // (DefaultRequest hat ihn schon gesetzt, aber wir loggen es nochmal)
        val resp = httpClient.post("$baseUrl/api/recipes") {
            contentType(ContentType.Application.Json)
            setBody(dto)
        }
        println("<<< createRecipe: HTTP ${resp.status}")
        val body = if (resp.status.isSuccess()) {
            resp.body<RecipeDTO>()
        } else {
            // für Debugging
            val text = resp.bodyAsText()
            println("<<< createRecipe Fehler-Body:\n$text")
            error("Fehler ${resp.status}")
        }
        println("<<< createRecipe: Parsed = $body")
        return body
    }

    suspend fun getAllRecipes(): List<RecipeDTO> {
        println(">>> getAllRecipes: URL = $baseUrl/api/recipes")
        val resp = httpClient.get("$baseUrl/api/recipes")
        println("<<< getAllRecipes: HTTP ${resp.status}")
        return if (resp.status.isSuccess()) {
            resp.body()
        } else {
            val text = resp.bodyAsText()
            println("<<< getAllRecipes Fehler-Body:\n$text")
            error("Fehler ${resp.status}")
        }
    }

}
