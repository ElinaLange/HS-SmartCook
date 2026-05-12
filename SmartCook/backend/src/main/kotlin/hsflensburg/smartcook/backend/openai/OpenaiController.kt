package hsflensburg.smartcook.backend.openai

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import hsflensburg.smartcook.backend.crawler.Crawler
import hsflensburg.smartcook.backend.image.RemoteImageService
import okhttp3.OkHttpClient
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.concurrent.TimeUnit
import hsflensburg.smartcook.dto.CreateRecipeRequest
import kotlinx.serialization.json.Json as JsonSerial


data class FetchRequest(val url: String)
data class CustomRequest(val recipe: CreateRecipeRequest, val keyword: String)
data class JsonLdResult(val jsonLdBlocks: List<JsonNode>)

@RestController
@RequestMapping("/api/openai")
class OpenaiController (
    private val remoteImageService: RemoteImageService
){
    private val json = JsonSerial {
        ignoreUnknownKeys = true
    }
    private val crawler = Crawler()
    private val mapper = ObjectMapper()
    private val requestBuilder = OpenAiRequestBuilder();
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .readTimeout(300, TimeUnit.SECONDS)     // Header/Data dürfen länger dauern
        .callTimeout(330, TimeUnit.SECONDS)     // gesamte Call-Dauer
        .retryOnConnectionFailure(true)
        .pingInterval(30, TimeUnit.SECONDS)     // hält HTTP/2-Streams lebendig
        .build()

    /**
     * Bastelt aus einer Url ein fertiges CreateRecipeDto
     * Input: url als Json im Body der Request
     * Output: CreateRecipeDto als Json
     */
    @PostMapping(
        "/fetch",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun fetchRecipeFromUrl(@RequestBody request: FetchRequest): CreateRecipeRequest {
        // 1. JSON-LD aus der Webseite holen und in einen String packen
        val jsonResponse = JsonLdResult(crawler.fetchJsonLdBlocks(request.url, client)).toString()

        // 2. OpenAI-Request bauen und absenden
        val requestOpenAI = requestBuilder.fetchRecipeFromUrlRequest(jsonResponse)
        client.newCall(requestOpenAI).execute().use { response ->
            if (!response.isSuccessful) {
                throw RuntimeException("Error: ${response.code} ${response.message}")
            }

            // 3. Roh-Antwort in String
            val rawResponse = response.body?.string().orEmpty()
            val rootNode = mapper.readTree(rawResponse)

            // 4. Extrahiere den Text-Block mit den Markdown-Fences
            val textWithFences = rootNode
                .path("output").get(0)
                .path("content").get(0)
                .path("text").asText()

            // 5. Token-Usage nur zum Debuggen
            val usageNode = rootNode.path("usage")
            if (!usageNode.isMissingNode) {
                val totalTokens = usageNode.path("total_tokens").asInt(-1)
                println("OpenAI Token Usage total: $totalTokens")
            } else {
                println("OpenAI-Response had no `usage`-field.")
            }

            // 6. Entferne die ```json-Fences und parse in dein DTO
            val jsonPayload = textWithFences
                .removePrefix("```json")
                .removeSuffix("```")
                .trim()

            val dto = json.decodeFromString<CreateRecipeRequest>(jsonPayload)

            val imported = dto.imageUrl
                ?.takeIf { it.startsWith("http") }
                ?.let { remoteImageService.downloadAndStore(it, referer = request.url) }

            return if (imported != null) dto.copy(imageUrl = imported) else dto.copy(imageUrl = null)
        }
    }
//    fun fetchRecipeFromUrl(@RequestBody request: FetchRequest): CreateRecipeRequest {
//        // 1. JSON-LD aus der Webseite holen und in einen String packen
//        val jsonResponse = JsonLdResult(crawler.fetchJsonLdBlocks(request.url, client)).toString()
//
//        // 2. OpenAI-Request bauen und absenden
//        val requestOpenAI = requestBuilder.fetchRecipeFromUrlRequest(jsonResponse)
//        client.newCall(requestOpenAI).execute().use { response ->
//            if (!response.isSuccessful) {
//                throw RuntimeException("Error: ${response.code} ${response.message}")
//            }
//
//            // 3. Roh-Antwort in String
//            val rawResponse = response.body?.string().orEmpty()
//            val rootNode = mapper.readTree(rawResponse)
//
//            // 4. Extrahiere den Text-Block mit den Markdown-Fences
//            val textWithFences = rootNode
//                .path("output")
//                .get(0)
//                .path("content")
//                .get(0)
//                .path("text")
//                .asText()
//
//            // 5. Token-Usage nur zum Debuggen
//            val usageNode = rootNode.path("usage")
//            if (!usageNode.isMissingNode) {
//                val totalTokens = usageNode.path("total_tokens").asInt(-1)
//                println("OpenAI Token Usage total: $totalTokens")
//            } else {
//                println("OpenAI-Response had no `usage`-field.")
//            }
//
//            // 6. Entferne die ```json-Fences und parse in dein DTO
//            val jsonPayload = textWithFences
//                .removePrefix("```json")
//                .removeSuffix("```")
//                .trim()
//
//            val dto = json.decodeFromString<CreateRecipeRequest>(jsonPayload)
//
//            // --- NEU: Bild runterladen + lokale URL setzen ---
//            val localPath = dto.imageUrl
//                ?.takeIf { it.startsWith("http") }
//                ?.let { remoteImageService.downloadAndStore(it, client) }
//
//            return if (localPath != null) dto.copy(imageUrl = localPath) else dto
//        }
//    }


    @PostMapping("/custom")
    fun customRecipe(@RequestBody request: CustomRequest): CreateRecipeRequest {

        val requestOpenAI = requestBuilder.changeRecipeWithAiRequest(request.recipe.toString(), request.keyword)
        client.newCall(requestOpenAI).execute().use { response ->
            if (!response.isSuccessful) {
                println("Fehler: ${response.code} ${response.message}")
            }

            val rawResponse = response.body?.string().orEmpty()
            val rootNode = mapper.readTree(rawResponse)
            val textWithFences = rootNode
                .path("output")
                .get(0)
                .path("content")
                .get(0)
                .path("text")
                .asText()

            val usageNode = rootNode.path("usage")
            if (!usageNode.isMissingNode) {
                val totalTokens = usageNode.path("total_tokens").asInt(-1)
                println("OpenAI Token Usage total: $totalTokens")
            } else {
                println("OpenAI-Response had no `usage`-field.")
            }

            // 6. Entferne die ```json-Fences und parse in dein DTO
            val jsonPayload = textWithFences
                .removePrefix("```json")
                .removeSuffix("```")
                .trim()

            return json.decodeFromString<CreateRecipeRequest>(jsonPayload)
        }
    }
}
