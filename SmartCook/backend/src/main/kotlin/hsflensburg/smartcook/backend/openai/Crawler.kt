package hsflensburg.smartcook.backend.crawler

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Document

class Crawler {
    private val mapper = ObjectMapper()

    fun fetchJsonLdBlocks(targetUrl: String, client: OkHttpClient): List<JsonNode> {
        val url = targetUrl.trim()
        val httpRequest = Request.Builder()
            .url(url)
            .get()
            .build()

        val html = client.newCall(httpRequest).execute().use { response ->
            if (!response.isSuccessful) {
                throw RuntimeException("Error at Get Request: HTTP ${response.code}")
            }
            response.body?.string() ?: ""
        }

        val document: Document = Jsoup.parse(html)
        val scriptElements = document.select("script[type=application/ld+json]")

        val foundBlocks = mutableListOf<JsonNode>()
        for (elem in scriptElements) {
            val jsonText = elem.data()
            try {
                val node = mapper.readTree(jsonText)
                when {
                    node.isObject && node.has("@context") -> {
                        foundBlocks.add(node)
                    }
                    node.isArray -> {
                        node.forEach { child ->
                            if (child.isObject && child.has("@context")) {
                                foundBlocks.add(child)
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }

        return foundBlocks
    }
}
