package com.careconnect.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careconnect.app.domain.ConnectionStatus
import com.careconnect.app.domain.RequestStatus
import com.careconnect.app.ui.*
import com.careconnect.app.ui.theme.*

@Composable
fun ConnectionsScreen(vm: AppViewModel) {
    val me = vm.currentUser ?: return
    var subTab by remember { mutableIntStateOf(0) } // 0=Active, 1=Requests, 2=Favourites, 3=History
    val tabs = listOf("Active", "Requests", "Saved", "History")
    val all = vm.myConnections()
    val filtered = when (subTab) {
        0 -> all.filter { it.status == ConnectionStatus.ACCEPTED }
        1 -> all.filter { it.status == ConnectionStatus.PENDING }
        2 -> all.filter { it.status == ConnectionStatus.ACCEPTED && me.id in it.favourites }
        else -> all.filter { it.status in listOf(ConnectionStatus.DECLINED, ConnectionStatus.REMOVED) }
    }
    val mentorshipReqs = vm.myMentorshipRequests()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Connections", style = MaterialTheme.typography.headlineMedium)

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    shape = SegmentedButtonDefaults.itemShape(idx, tabs.size)
                ) { Text(label) }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (filtered.isEmpty() && !(subTab == 1 && mentorshipReqs.isNotEmpty())) {
                item { CareCard { Text("No connections in this view yet.") } }
            }

            items(filtered, key = { it.id }) { conn ->
                val other = vm.userById(conn.otherUserId(me.id)) ?: return@items
                val isFav = me.id in conn.favourites
                CareCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        InitialAvatar(other.name)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(other.name, style = MaterialTheme.typography.titleMedium)
                            Text("${other.category.label} • ${conn.status.name}", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (conn.status == ConnectionStatus.ACCEPTED) {
                            IconButton(onClick = { vm.toggleFavourite(conn.id) }) {
                                Icon(
                                    if (isFav) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = if (isFav) "Remove from favourites" else "Save to favourites",
                                    tint = if (isFav) MutedPeach else MutedSlate
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    when (conn.status) {
                        ConnectionStatus.PENDING -> {
                            if (conn.requestedBy != me.id) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { vm.respondToConnection(conn.id, accept = true) },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    ) { Text("Accept") }
                                    OutlinedButton(
                                        onClick = { vm.respondToConnection(conn.id, accept = false) },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    ) { Text("Decline") }
                                }
                            } else {
                                Text("Waiting for ${other.name} to accept.", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        ConnectionStatus.ACCEPTED -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { vm.activeChatConnectionId = conn.id },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) { Text("Message") }
                                OutlinedButton(
                                    onClick = { vm.removeConnection(conn.id) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) { Text("Remove", color = DangerRed) }
                            }
                        }
                        else -> Text("Messaging is closed for this connection.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (subTab == 1 && mentorshipReqs.isNotEmpty()) {
                item { Text("Mentorship Requests", style = MaterialTheme.typography.titleLarge) }
                items(mentorshipReqs, key = { it.id }) { req ->
                    val otherId = if (req.mentorId == me.id) req.menteeId else req.mentorId
                    val other = vm.userById(otherId)
                    CareCard(containerColor = SageContainer) {
                        Text("${other?.name ?: "User"} • ${req.status.name}", style = MaterialTheme.typography.titleMedium)
                        Text("Goal: ${req.goal}", style = MaterialTheme.typography.bodyLarge)
                        if (req.mentorId == me.id && req.status == RequestStatus.PENDING) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { vm.respondToMentorshipRequest(req.id, true) }, modifier = Modifier.weight(1f)) { Text("Accept") }
                                OutlinedButton(onClick = { vm.respondToMentorshipRequest(req.id, false) }, modifier = Modifier.weight(1f)) { Text("Decline") }
                            }
                        }
                    }
                }
            }
        }
    }
}
