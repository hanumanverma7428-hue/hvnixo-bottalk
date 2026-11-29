package com.hvnixo.bottalk.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hvnixo.bottalk.data.BotBridge
import com.hvnixo.bottalk.data.ChatMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
  private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
  val messages: StateFlow<List<ChatMessage>> = _messages
  private var lastId = 0L

  init {
    viewModelScope.launch {
      while (true) {
        val fresh = BotBridge.poll(lastId)
        if (fresh.isNotEmpty()) {
          lastId = fresh.maxOf { it.id }
          _messages.value = (_messages.value + fresh).distinctBy { it.id }
        }
        delay(2500)
      }
    }
  }

  fun send(text: String) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    _messages.value = _messages.value + ChatMessage(
      id = System.currentTimeMillis(), text = clean, fromBot = false,
      ts = System.currentTimeMillis() / 1000
    )
    viewModelScope.launch {
      if (!BotBridge.send(clean)) {
        _messages.value = _messages.value + ChatMessage(
          id = System.currentTimeMillis() + 1,
          text = "Bridge se connection nahi bana. Re-try kar rahe hain...",
          fromBot = true, ts = System.currentTimeMillis() / 1000
        )
      }
    }
  }
}
