package com.hvnixo.bottalk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.hvnixo.bottalk.data.AppPrefs
import com.hvnixo.bottalk.ui.ChatScreen
import com.hvnixo.bottalk.ui.ChatViewModel
import com.hvnixo.bottalk.ui.SettingsScreen

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    AppPrefs.init(applicationContext)
    setContent {
      var settings by remember { mutableStateOf(false) }
      val vm: ChatViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
      if (settings) SettingsScreen(status = vm.status.value, onBack = { settings = false }, onClear = vm::clear)
      else ChatScreen(vm = vm, onSettings = { settings = true })
    }
  }
}
