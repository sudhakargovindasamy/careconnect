package com.careconnect.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careconnect.app.domain.*
import com.careconnect.app.ui.AppViewModel
import com.careconnect.app.ui.CareCard
import com.careconnect.app.ui.theme.DangerRed
import com.careconnect.app.ui.theme.SoftSage

@Composable
fun AdminScreen(vm: AppViewModel) {
    val me = vm.currentUser ?: return
    if (me.category != UserCategory.ADMIN) return

    var tab by remember { mutableIntStateOf(0) } // 0=Reports, 1=Mentors, 2=Users, 3=Stories
    val tabs = listOf("Reports", "Mentors", "Users", "Stories")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { vm.showAdmin = false }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Admin Moderation Console", style = MaterialTheme.typography.titleLarge)
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    shape = SegmentedButtonDefaults.itemShape(idx, tabs.size)
                ) { Text(label) }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (tab) {
                0 -> {
                    val reports = vm.allReports()
                    if (reports.isEmpty()) item { CareCard { Text("No reports in the queue.") } }
                    items(reports, key = { it.id }) { report ->
                        CareCard {
                            Text("${report.targetType.name} • ${report.status.name}", color = SoftSage)
                            Text("Reason: ${report.reason}", style = MaterialTheme.typography.titleMedium)
                            Text("Target ID: ${report.targetId}", style = MaterialTheme.typography.bodyMedium)
                            if (report.status != ReportStatus.RESOLVED) {
                                Spacer(Modifier.height(8.dp))
                                Button(onClick = { vm.resolveReport(report.id, "Reviewed and action taken") }) {
                                    Text("Mark Resolved")
                                }
                            }
                        }
                    }
                }
                1 -> {
                    items(vm.allMentors(), key = { it.first.id }) { (user, mp) ->
                        CareCard {
                            Text(user.name, style = MaterialTheme.typography.titleMedium)
                            Text("Status: ${mp.verificationStatus.name}", color = SoftSage)
                            Text("Expertise: ${mp.expertise.joinToString(", ")}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { vm.verifyMentor(user.id, true) }, modifier = Modifier.weight(1f)) { Text("Approve") }
                                OutlinedButton(onClick = { vm.verifyMentor(user.id, false) }, modifier = Modifier.weight(1f)) { Text("Reject", color = DangerRed) }
                            }
                        }
                    }
                }
                2 -> {
                    items(vm.allUsers().filter { it.category != UserCategory.ADMIN }, key = { it.id }) { user ->
                        CareCard {
                            Text(user.name, style = MaterialTheme.typography.titleMedium)
                            Text("${user.category.label} • ${user.status.name}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { vm.toggleUserSuspension(user.id) }) {
                                Text(
                                    if (user.status == AccountStatus.ACTIVE) "Suspend Account" else "Reactivate Account",
                                    color = if (user.status == AccountStatus.ACTIVE) DangerRed else SoftSage
                                )
                            }
                        }
                    }
                }
                else -> {
                    items(vm.allStories(), key = { it.id }) { story ->
                        CareCard {
                            Text(story.title, style = MaterialTheme.typography.titleMedium)
                            Text("By ${story.authorName} • ${story.status.name}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(onClick = { vm.moderateStory(story.id, StoryStatus.PUBLISHED) }, modifier = Modifier.weight(1f)) { Text("Publish", maxLines = 1) }
                                OutlinedButton(onClick = { vm.moderateStory(story.id, StoryStatus.HIDDEN) }, modifier = Modifier.weight(1f)) { Text("Hide", maxLines = 1) }
                                OutlinedButton(onClick = { vm.moderateStory(story.id, StoryStatus.REMOVED) }, modifier = Modifier.weight(1f)) { Text("Remove", color = DangerRed, maxLines = 1) }
                            }
                        }
                    }
                }
            }
        }
    }
}
