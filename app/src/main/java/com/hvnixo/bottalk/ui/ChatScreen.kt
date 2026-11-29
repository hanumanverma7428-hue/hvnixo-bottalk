package com.hvnixo.bottalk.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(vm: ChatViewModel = viewModel()) {
  val messages by vm.messages.collectAsState()
  var input by remember { mutableStateOf("") }
  val listState = rememberLazyListState()
  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
  }
  Scaffold(
    topBar = { TopAppBar(title = { Text("HVNIXO BotTalk") }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2563EB), titleContentColor = Color.White)) },
    containerColor = Color(0xFFF8FAFF)
  ) { pad ->
    Column(Modifier.padding(pad).fillMaxSize()) {
      LazyColumn(state = listState, modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
        items(messages) { m ->
          val mine = !m.fromBot
          Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
            Surface(shape = RoundedCornerShape(16.dp), color = if (mine) Color(0xFF2563EB) else Color.White, tonalElevation = 1.dp) {
              Text(m.text, color = if (mine) Color.White else Color(0xFF0F172A), modifier = Modifier.padding(12.dp))
            }
          }
        }
      }
      Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f), placeholder = { Text("Message...") })
        Spacer(Modifier.width(8.dp))
        Button(onClick = { vm.send(input); input = "" }, enabled = input.isNotBlank()) { Text("Send") }
      }
    }
  }
}
