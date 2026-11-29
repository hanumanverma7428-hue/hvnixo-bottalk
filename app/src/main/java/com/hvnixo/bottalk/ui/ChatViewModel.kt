package com.hvnixo.bottalk.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hvnixo.bottalk.data.AppPrefs
import com.hvnixo.bottalk.data.BotBridge
import com.hvnixo.bottalk.data.BridgeStatus
import com.hvnixo.bottalk.data.ChatMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
  private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
  val messages: StateFlow<List<ChatMessage>> = _messages
  private val _pending = MutableStateFlow(false)
  val pending: StateFlow<Boolean> = _pending
  private val _status = MutableStateFlow(BridgeStatus(false, "check karein", false, false))
  val status: StateFlow<BridgeStatus> = _status
  private var lastId = 0L
  private var cycles = 0

  init {
    viewModelScope.launch {
      while (true) {
        _status.value = BotBridge.status()
        val fresh = BotBridge.poll(lastId)
        if (fresh.isNotEmpty()) {
          lastId = fresh.maxOf { it.id }
          _messages.value = (_messages.value + fresh).distinctBy { it.id }
          if (fresh.any { it.fromBot }) _pending.value = false
        }
        cycles++
        if (cycles % 6 == 0 && _pending.value) {
          _messages.value = _messages.value + ChatMessage(
            System.currentTimeMillis(), "Abhi reply aa raha hai...", true,
            System.currentTimeMillis() / 1000)
        }
        delay(2500)
      }
    }
  }

  fun send(text: String) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    _messages.value = _messages.value + ChatMessage(
      System.currentTimeMillis(), clean, false, System.currentTimeMillis() / 1000)
    _pending.value = true
    viewModelScope.launch {
      if (!BotBridge.send(clean)) {
        _pending.value = false
        _messages.value = _messages.value + ChatMessage(
          System.currentTimeMillis() + 1, "Bridge offline. Settings me URL check karein.",
          true, System.currentTimeMillis() / 1000)
      }
    }
  }

  fun clear() {
    _messages.value = emptyList()
    lastId = 0L
    _pending.value = false
    AppPrefs.clearChat()
  }
}
