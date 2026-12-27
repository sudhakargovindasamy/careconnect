package com.careconnect.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.careconnect.app.domain.ConnectionStatus
import com.careconnect.app.domain.MessageType
import com.careconnect.app.domain.ReportTargetType
import com.careconnect.app.ui.*
import com.careconnect.app.ui.theme.*

@Composable
fun ConversationListScreen(vm: AppViewModel) {
    val me = vm.currentUser ?: return
    val active = vm.myConnections().filter { it.status == ConnectionStatus.ACCEPTED }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Messages", style = MaterialTheme.typography.headlineMedium)

        if (active.isEmpty()) {
            CareCard {
                Text("Messaging unlocks only after mutual acceptance.", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text("Accept a request or discover a new connection to start chatting.", style = MaterialTheme.typography.bodyMedium)
            }
            return
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(active, key = { it.id }) { conn ->
                val other = vm.userById(conn.otherUserId(me.id)) ?: return@items
                val lastMsg = vm.messagesFor(conn.id).lastOrNull()
                CareCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        InitialAvatar(other.name)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(other.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                lastMsg?.content ?: "Start with today’s conversation starter!",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1
                            )
                        }
                        Button(
                            onClick = { vm.activeChatConnectionId = conn.id },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Chat") }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatScreen(vm: AppViewModel, connectionId: String) {
    val me = vm.currentUser ?: return
    val conn = vm.myConnections().find { it.id == connectionId } ?: return
    val other = vm.userById(conn.otherUserId(me.id)) ?: return
    val messages = vm.messagesFor(connectionId)

    var draft by remember(connectionId) { mutableStateOf("") }
    var showReport by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = CardWhite, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { vm.activeChatConnectionId = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                InitialAvatar(other.name, sizeDp = 40)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(other.name, style = MaterialTheme.typography.titleMedium)
                    Text(other.category.label, style = MaterialTheme.typography.bodyMedium)
                }
                TextButton(onClick = { showReport = true }) { Text("Report") }
                TextButton(onClick = { vm.blockUser(other.id) }) { Text("Block", color = DangerRed) }
            }
        }

        // Daily starter helper chip
        Surface(color = PeachContainer, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Starter: ${vm.dailyStarter()}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = { draft = vm.dailyStarter() }) { Text("Use") }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderId == me.id
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        color = if (isMine) SageContainer else CardWhite,
                        shape = MaterialTheme.shapes.medium,
                        shadowElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (msg.type == MessageType.VOICE) {
                                Text("Voice message (0:12)", fontWeight = FontWeight.SemiBold, color = SoftSage)
                            }
                            Text(msg.content, style = MaterialTheme.typography.bodyLarge)
                            msg.scamWarning?.let { warning ->
                                Spacer(Modifier.height(6.dp))
                                Surface(color = WarningAmberBg, shape = MaterialTheme.shapes.small) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Warning, contentDescription = "Warning", tint = WarningAmberText, modifier = Modifier.size(18.dp))
                                        Text(warning, color = WarningAmberText, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(color = CardWhite, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { vm.sendMessage(connectionId, "Voice note recorded", MessageType.VOICE) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Send voice message", tint = SoftSage)
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Write a kind message...") },
                    modifier = Modifier.weight(1f),
                    maxLines = 3
                )
                IconButton(
                    onClick = {
                        if (vm.sendMessage(connectionId, draft)) draft = ""
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = SoftSage)
                }
            }
        }
    }

    if (showReport) {
        ReportDialog(
            targetLabel = other.name,
            targetType = ReportTargetType.USER,
            onDismiss = { showReport = false },
            onSubmit = { reason ->
                vm.report(ReportTargetType.USER, other.id, reason)
                showReport = false
            }
        )
    }
}
