package com.hvnixo.bottalk.data

import android.content.Context

object AppPrefs {
  private const val NAME = "bottalk_prefs"
  private var prefs: android.content.SharedPreferences? = null
  fun init(ctx: Context) { prefs = ctx.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE) }
  private fun p() = prefs ?: throw IllegalStateException("AppPrefs.init not called")
  var bridgeUrl: String
    get() = p().getString("bridge_url", "http://127.0.0.1:8765") ?: "http://127.0.0.1:8765"
    set(v) = p().edit().putString("bridge_url", v.trimEnd('/')).apply()
  var language: String
    get() = p().getString("language", "Hindi") ?: "Hindi"
    set(v) = p().edit().putString("language", v).apply()
  var darkTheme: Boolean
    get() = p().getBoolean("dark", false)
    set(v) = p().edit().putBoolean("dark", v).apply()
  var notifications: Boolean
    get() = p().getBoolean("notifications", true)
    set(v) = p().edit().putBoolean("notifications", v).apply()
  fun clearChat() { p().edit().putLong("cleared_at", System.currentTimeMillis()).apply() }
}
