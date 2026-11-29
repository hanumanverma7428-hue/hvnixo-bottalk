package com.hvnixo.bottalk.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hvnixo.bottalk.data.AppPrefs
import com.hvnixo.bottalk.data.BridgeStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(status: BridgeStatus, onBack: () -> Unit, onClear: () -> Unit) {
  var url by remember { mutableStateOf(AppPrefs.bridgeUrl) }
  var lang by remember { mutableStateOf(AppPrefs.language) }
  var dark by remember { mutableStateOf(AppPrefs.darkTheme) }
  var notif by remember { mutableStateOf(AppPrefs.notifications) }
  var saved by remember { mutableStateOf(false) }

  Scaffold(topBar = {
    TopAppBar(title = { Text("Settings") }, navigationIcon = {
      TextButton(onClick = onBack) { Text("Back") }
    })
  }) { pad ->
    Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Text("Bot connection", style = MaterialTheme.typography.titleMedium)
      Text("Bridge: ${if (status.online) "connected" else "offline"} · ${status.service}")
      Text("Agent: ${if (status.agentConnected) "connected" else "not connected"}")
      Text("Channel: ${if (status.channelReady) "ready" else "not ready"}")
      OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Bridge URL") },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
      Text("Telegram token app mein nahi hota — ye sirf local bridge URL hai.",
        style = MaterialTheme.typography.bodySmall)

      Divider()
      Text("Language", style = MaterialTheme.typography.titleMedium)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Hindi", "English").forEach { l ->
          FilterChip(selected = lang == l, onClick = { lang = l; AppPrefs.language = l }, label = { Text(l) })
        }
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Dark theme"); Switch(checked = dark, onCheckedChange = { dark = it; AppPrefs.darkTheme = it })
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Notifications"); Switch(checked = notif, onCheckedChange = { notif = it; AppPrefs.notifications = it })
      }
      Button(onClick = { AppPrefs.bridgeUrl = url; saved = true }, modifier = Modifier.fillMaxWidth()) {
        Text(if (saved) "Saved ✓" else "Save connection")
      }
      OutlinedButton(onClick = { onClear(); saved = false }, modifier = Modifier.fillMaxWidth()) { Text("Clear chat history") }
      Text("HVNIXO BotTalk · Your AI Agent. One Chat Away.", style = MaterialTheme.typography.bodySmall)
    }
  }
}
