package com.mahilashakti.unnati.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Thin wrapper around the Gemini REST API.
 *
 * FIX 1: The original code embedded `$prompt` directly inside a raw JSON string,
 *         which breaks whenever the prompt contains quotes or newlines.
 *         Now the request body is built with JSONObject so escaping is handled safely.
 *
 * FIX 2: Added proper error-stream reading so HTTP 4xx/5xx responses surface
 *         a useful message instead of silently returning a generic string.
 */
class GeminiService(private val apiKey: String) {

    private val baseUrl =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-flash-lite:generateContent"

    suspend fun askFinancialQuestion(question: String, contextData: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("$baseUrl?key=$apiKey")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.doOutput = true
                connection.connectTimeout = 15_000
                connection.readTimeout = 30_000

                // Build JSON safely — no manual string interpolation
                val prompt = """
                    System: You are an expert financial advisor for 'Mahila Shakti Unnati', helping women in self-help groups.
                    Context Data: $contextData
                    User Question: $question
                """.trimIndent()
                val requestBody = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().apply {
                                    put("text", prompt)
                                })
                            })
                        })
                    })
                }

                connection.outputStream.use { os ->
                    val bytes = requestBody.toString().toByteArray(Charsets.UTF_8)
                    os.write(bytes)
                }

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseStr = connection.inputStream.bufferedReader().use { it.readText() }
                    JSONObject(responseStr)
                        .getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text")
                } else {
                    val errorBody = connection.errorStream?.bufferedReader()?.use { it.readText() }
                        ?: "No error body"
                    "API Error $responseCode: $errorBody"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                "Failed to connect to GenAI service: ${e.message}"
            }
        }
    }
}
