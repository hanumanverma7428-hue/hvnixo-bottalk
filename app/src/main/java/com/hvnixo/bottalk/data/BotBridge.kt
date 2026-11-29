package com.hvnixo.bottalk.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ChatMessage(val id: Long, val text: String, val fromBot: Boolean, val ts: Long)
data class BridgeStatus(val online: Boolean, val service: String, val agentConnected: Boolean, val channelReady: Boolean)

object BotBridge {
  private val base get() = AppPrefs.bridgeUrl.trimEnd('/')

  private fun get(path: String): String? = try {
    val conn = URL("$base$path").openConnection() as HttpURLConnection
    conn.connectTimeout = 5000; conn.readTimeout = 5000
    if (conn.responseCode in 200..299) conn.inputStream.bufferedReader().use { it.readText() } else null
  } catch (e: Exception) { null }

  suspend fun status(): BridgeStatus = withContext(Dispatchers.IO) {
    val body = get("/status")
    if (body == null) BridgeStatus(false, "offline", false, false)
    else try {
      val o = JSONObject(body)
      BridgeStatus(o.optBoolean("ok", false), o.optString("service", "unknown"),
        o.optBoolean("agent_connected", false), o.optBoolean("channel_ready", false))
    } catch (e: Exception) { BridgeStatus(false, "bad response", false, false) }
  }

  suspend fun send(text: String): Boolean = withContext(Dispatchers.IO) {
    try {
      val conn = URL("$base/send").openConnection() as HttpURLConnection
      conn.requestMethod = "POST"; conn.doOutput = true
      conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
      conn.connectTimeout = 8000; conn.readTimeout = 8000
      conn.outputStream.use { it.write(JSONObject().put("text", text).toString().toByteArray(Charsets.UTF_8)) }
      conn.responseCode in 200..299
    } catch (e: Exception) { false }
  }

  suspend fun poll(since: Long): List<ChatMessage> = withContext(Dispatchers.IO) {
    val body = get("/poll?since=$since") ?: return@withContext emptyList()
    try {
      val arr = JSONObject(body).getJSONArray("messages")
      (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        ChatMessage(o.getLong("id"), o.getString("text"), o.optBoolean("from_bot", true), o.getLong("ts"))
      }
    } catch (e: Exception) { emptyList() }
  }
}
