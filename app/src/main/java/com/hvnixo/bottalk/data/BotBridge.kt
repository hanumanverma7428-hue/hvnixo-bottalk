package com.hvnixo.bottalk.data

import com.hvnixo.bottalk.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ChatMessage(val id: Long, val text: String, val fromBot: Boolean, val ts: Long)

object BotBridge {
  private val base get() = BuildConfig.BRIDGE_URL.trimEnd('/')

  suspend fun send(text: String): Boolean = withContext(Dispatchers.IO) {
    try {
      val conn = URL("$base/send").openConnection() as HttpURLConnection
      conn.requestMethod = "POST"
      conn.doOutput = true
      conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
      conn.connectTimeout = 8000; conn.readTimeout = 8000
      conn.outputStream.use { it.write(JSONObject().put("text", text).toString().toByteArray()) }
      conn.responseCode in 200..299
    } catch (e: Exception) { false }
  }

  suspend fun poll(since: Long): List<ChatMessage> = withContext(Dispatchers.IO) {
    try {
      val conn = URL("$base/poll?since=$since").openConnection() as HttpURLConnection
      conn.connectTimeout = 8000; conn.readTimeout = 8000
      val body = conn.inputStream.bufferedReader().use { it.readText() }
      val arr = JSONObject(body).getJSONArray("messages")
      (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        ChatMessage(o.getLong("id"), o.getString("text"), o.optBoolean("from_bot", true), o.getLong("ts"))
      }
    } catch (e: Exception) { emptyList() }
  }
}
