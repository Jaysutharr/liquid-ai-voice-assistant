package com.example.ai

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ChatMessagePrompt(val role: String, val text: String)

interface AiRepository {
    suspend fun generateResponseStream(prompt: String, history: List<ChatMessagePrompt> = emptyList(), onStatusUpdate: ((String) -> Unit)? = null): Flow<String>
}

class GroqAiRepository(private val context: Context) : AiRepository {
    override suspend fun generateResponseStream(prompt: String, history: List<ChatMessagePrompt>, onStatusUpdate: ((String) -> Unit)?): Flow<String> = flow {
        val key = context.getSharedPreferences("groq", 0).getString("key", "").orEmpty()
        check(key.isNotBlank()) { "Add your Groq API key in Settings." }
        val messages = JSONArray()
        fun add(role: String, text: String) { messages.put(JSONObject().put("role", role).put("content", text)) }
        add("system", "You are Liquid AI, a warm, concise voice assistant. Answers must be easy to speak aloud, without tables. Reply in the language and script of the user's latest message (English, Hindi, Gujarati or other).")
        history.filter { it.text.isNotBlank() }.takeLast(6).forEach { add(if (it.role == "user") "user" else "assistant", it.text) }
        if (history.lastOrNull()?.text != prompt) add("user", prompt)
        var code = 0
        for (model in listOf("openai/gpt-oss-120b", "openai/gpt-oss-20b")) {
            val c = URL("https://api.groq.com/openai/v1/chat/completions").openConnection() as HttpURLConnection
            try {
                c.requestMethod = "POST"
                c.connectTimeout = 15000
                c.readTimeout = 60000
                c.doOutput = true
                c.setRequestProperty("Authorization", "Bearer " + key.trim())
                c.setRequestProperty("Content-Type", "application/json")
                val body = JSONObject().put("model", model).put("messages", messages).put("stream", true)
                c.outputStream.use { it.write(body.toString().toByteArray()) }
                code = c.responseCode
                if (code == 200) {
                    c.inputStream.bufferedReader().use { reader ->
                        while (true) {
                            val line = reader.readLine() ?: break
                            if (!line.startsWith("data:")) continue
                            val data = line.removePrefix("data:").trim()
                            if (data == "[DONE]") break
                            val delta = JSONObject(data).optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("delta") ?: continue
                            if (!delta.isNull("content")) emit(delta.optString("content"))
                        }
                    }
                    return@flow
                }
            } finally { c.disconnect() }
            if (code != 429 && code < 500) break
        }
        error(when (code) { 401 -> "Groq rejected the API key."; 429 -> "Groq usage limit reached. Try again later."; else -> "Groq error ($code)." })
    }.flowOn(Dispatchers.IO)
}
