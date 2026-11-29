package com.hvnixo.bottalk.ui

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import com.hvnixo.bottalk.R
import com.hvnixo.bottalk.data.AppPrefs
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(vm: ChatViewModel = viewModel(), onSettings: () -> Unit) {
  val messages by vm.messages.collectAsState()
  val pending by vm.pending.collectAsState()
  val status by vm.status.collectAsState()
  var input by remember { mutableStateOf("") }
  var drawer by remember { mutableStateOf(false) }
  val listState = rememberLazyListState()
  val clip = LocalClipboardManager.current
  val voice = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
    val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
    if (!spoken.isNullOrBlank()) vm.send(spoken)
  }
  fun startVoice() {
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
      putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
      putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (AppPrefs.language == "Hindi") "hi-IN" else "en-US")
      putExtra(RecognizerIntent.EXTRA_PROMPT, "Boliye...")
    }
    voice.launch(intent)
  }
  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
  }
  ModalNavigationDrawer(
    drawerState = DrawerState(if (drawer) DrawerValue.Open else DrawerValue.Closed),
    gesturesEnabled = drawer,
    drawerContent = {
      ModalDrawerSheet {
        Image(painterResource(R.mipmap.ic_launcher), contentDescription = "HVNIXO BotTalk logo",
          modifier = Modifier.padding(start = 16.dp, top = 16.dp).size(64.dp))
        Text("HVNIXO BotTalk", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 16.dp))
        Text("Your AI Agent. One Chat Away.", style = MaterialTheme.typography.bodySmall,
          modifier = Modifier.padding(horizontal = 16.dp))
        HorizontalDivider()
        NavigationItem(onClick = { vm.clear(); drawer = false }, icon = Icons.Rounded.Add, label = "New chat")
        NavigationItem(onClick = { onSettings(); drawer = false }, icon = Icons.Rounded.Settings, label = "Settings")
        HorizontalDivider()
        Text("Bridge: ${if (status.online) "connected" else "offline"}",
          style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(16.dp))
      }
    }
  ) {
    Scaffold(
      topBar = {
        TopAppBar(
          title = { Text("HVNIXO BotTalk") },
          navigationIcon = { IconButton(onClick = { drawer = true }) { Icon(Icons.Rounded.Menu, "Menu") } },
          actions = {
            IconButton(onClick = { startVoice() }) { Icon(Icons.Rounded.Mic, "Voice input") }
            IconButton(onClick = onSettings) { Icon(Icons.Rounded.Settings, "Settings") }
          },
          colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2563EB), titleContentColor = Color.White,
            navigationIconContentColor = Color.White, actionIconContentColor = Color.White)
        )
      },
      containerColor = Color(0xFFF8FAFF)
    ) { pad ->
      Column(Modifier.padding(pad).fillMaxSize()) {
        if (!status.online) {
          Surface(color = Color(0xFFFFF3CD), modifier = Modifier.fillMaxWidth()) {
            Text("Bridge offline — Settings me URL check karein", color = Color(0xFF7A5B00),
              modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
          }
        }
        LazyColumn(state = listState, modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
          items(messages) { m ->
            val mine = !m.fromBot
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
              horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
              Surface(shape = RoundedCornerShape(16.dp), color = if (mine) Color(0xFF2563EB) else Color.White,
                tonalElevation = 1.dp, modifier = Modifier.widthIn(max = 300.dp)) {
                Column(Modifier.padding(12.dp)) {
                  Text(m.text, color = if (mine) Color.White else Color(0xFF0F172A))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(java.text.SimpleDateFormat("HH:mm").format(java.util.Date(m.ts * 1000)),
                      color = if (mine) Color(0xCCFFFFFF) else Color(0xFF94A3B8),
                      style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                    IconButton(onClick = { clip.setText(AnnotatedString(m.text)) },
                      modifier = Modifier.size(24.dp)) {
                      Icon(Icons.Rounded.ContentCopy, "Copy", modifier = Modifier.size(14.dp),
                        tint = if (mine) Color.White else Color(0xFF94A3B8))
                    }
                  }
                }
              }
            }
          }
          if (pending) {
            item {
              Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Start) {
                Surface(shape = RoundedCornerShape(12.dp), color = Color.White) {
                  Text("typing...", color = Color(0xFF64748B), modifier = Modifier.padding(10.dp))
                }
              }
            }
          }
        }
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
          OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f),
            placeholder = { Text("Message...") }, maxLines = 4)
          Spacer(Modifier.width(8.dp))
          FloatingActionButton(onClick = { vm.send(input); input = "" }, containerColor = Color(0xFF2563EB)) {
            Icon(Icons.Rounded.Send, "Send", tint = Color.White)
          }
        }
      }
    }
  }
}

@Composable
private fun NavigationItem(onClick: () -> Unit, icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
  NavigationDrawerItem(label = { Text(label) }, selected = false, onClick = onClick,
    icon = { Icon(icon, label) }, modifier = Modifier.padding(horizontal = 12.dp))
}
