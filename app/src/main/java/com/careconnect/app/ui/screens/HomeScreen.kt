package com.careconnect.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.careconnect.app.domain.ConnectionStatus
import com.careconnect.app.domain.UserCategory
import com.careconnect.app.ui.*
import com.careconnect.app.ui.theme.*

@Composable
fun HomeScreen(vm: AppViewModel) {
    val me = vm.currentUser ?: return
    val pendingCount = vm.myConnections().count { it.status == ConnectionStatus.PENDING && it.requestedBy != me.id }
    val activeCount = vm.myConnections().count { it.status == ConnectionStatus.ACCEPTED }
    val stories = vm.publishedStories().take(2)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InitialAvatar(me.name, sizeDp = 52)
            Column {
                Text("Hello, ${me.name.substringBefore(" ")}", style = MaterialTheme.typography.headlineMedium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(me.category.label, style = MaterialTheme.typography.bodyMedium)
                    if (me.verified) VerifiedBadge()
                }
            }
        }

        // Primary Home CTA per report §8.3
        CareCard(containerColor = SageContainer) {
            Text("Ready for a meaningful conversation?", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                "Matched by shared interests, purpose, and availability — never by appearance.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(14.dp))
            PrimaryActionButton(
                text = "FIND MY CONNECTION",
                onClick = {
                    vm.discoverSubMode = 0
                    vm.activeTab = AppTab.DISCOVER
                }
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            CareCard(modifier = Modifier.weight(1f)) {
                Text("$activeCount", style = MaterialTheme.typography.headlineMedium, color = SoftSage)
                Text("Active connections", style = MaterialTheme.typography.bodyMedium)
            }
            CareCard(modifier = Modifier.weight(1f)) {
                Text("$pendingCount", style = MaterialTheme.typography.headlineMedium, color = MutedPeach)
                Text("Pending requests", style = MaterialTheme.typography.bodyMedium)
            }
        }

        CareCard(containerColor = PeachContainer) {
            Text("Daily Conversation Starter", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text("“${vm.dailyStarter()}”", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    vm.discoverSubMode = 2
                    vm.activeTab = AppTab.DISCOVER
                },
                modifier = Modifier.weight(1f).heightIn(min = 52.dp)
            ) {
                Icon(Icons.Default.School, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Mentors")
            }
            OutlinedButton(
                onClick = { vm.showStories = true },
                modifier = Modifier.weight(1f).heightIn(min = 52.dp)
            ) {
                Icon(Icons.Default.AutoStories, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Stories")
            }
        }

        if (me.category == UserCategory.ADMIN) {
            PrimaryActionButton("Open Admin Moderation Console", onClick = { vm.showAdmin = true })
        }

        Text("Stories Across Generations", style = MaterialTheme.typography.titleLarge)
        stories.forEach { story ->
            CareCard {
                Text(story.theme, color = SoftSage, fontWeight = FontWeight.SemiBold)
                Text(story.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(story.body, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                Spacer(Modifier.height(6.dp))
                Text("By ${story.authorName}", style = MaterialTheme.typography.bodyMedium)
            }
        }

        CareCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = SoftSage)
                Text("Safety reminder: Never share OTPs, bank details, or send money.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
