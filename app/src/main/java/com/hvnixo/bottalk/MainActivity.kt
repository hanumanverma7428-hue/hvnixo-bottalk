package com.hvnixo.bottalk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hvnixo.bottalk.data.AppPrefs
import com.hvnixo.bottalk.ui.ChatScreen
import com.hvnixo.bottalk.ui.ChatViewModel
import com.hvnixo.bottalk.ui.SettingsScreen
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    AppPrefs.init(applicationContext)
    setContent {
      var showSplash by remember { mutableStateOf(true) }
      var settings by remember { mutableStateOf(false) }
      val vm: ChatViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
      LaunchedEffect(Unit) { delay(1100); showSplash = false }
      if (showSplash) {
        Column(Modifier.fillMaxSize().background(Color(0xFFF8FAFF)),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center) {
          Image(painterResource(R.mipmap.ic_launcher), contentDescription = "HVNIXO BotTalk",
            modifier = Modifier.size(140.dp))
          Spacer(Modifier.height(18.dp))
          Text("HVNIXO BotTalk", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
          Text("Your AI Agent. One Chat Away.", fontSize = 14.sp, color = Color(0xFF64748B))
        }
      } else if (settings) {
        SettingsScreen(status = vm.status.value, onBack = { settings = false }, onClear = vm::clear)
      } else {
        ChatScreen(vm = vm, onSettings = { settings = true })
      }
    }
  }
}
