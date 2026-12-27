package com.careconnect.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.careconnect.app.domain.*
import com.careconnect.app.ui.*
import com.careconnect.app.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(vm: AppViewModel) {
    val me = vm.currentUser ?: return
    var selectedInterest by remember { mutableStateOf<String?>(null) }
    var reportTarget by remember { mutableStateOf<UserProfile?>(null) }
    var mentorshipTarget by remember { mutableStateOf<UserProfile?>(null) }
    var mentorshipGoal by remember { mutableStateOf("") }

    val modes = listOf("Matches", "Friends", "Mentors")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Discover", style = MaterialTheme.typography.headlineMedium)

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            modes.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = vm.discoverSubMode == index,
                    onClick = { vm.discoverSubMode = index },
                    shape = SegmentedButtonDefaults.itemShape(index, modes.size)
                ) { Text(label) }
            }
        }

        if (vm.discoverSubMode != 2) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedInterest == null,
                        onClick = { selectedInterest = null },
                        label = { Text("All interests") }
                    )
                }
                items(CatalogOptions.interests.take(8)) { interest ->
                    FilterChip(
                        selected = selectedInterest == interest,
                        onClick = { selectedInterest = if (selectedInterest == interest) null else interest },
                        label = { Text(interest) }
                    )
                }
            }

            val matches = vm.rankedMatches(friendMode = vm.discoverSubMode == 1, interestFilter = selectedInterest)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (matches.isEmpty()) {
                    item {
                        CareCard { Text("No matches found for this filter yet. Try clearing the filter.") }
                    }
                }
                items(matches, key = { it.user.id }) { match ->
                    val existing = vm.connectionWith(match.user.id)
                    CareCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            InitialAvatar(match.user.name, background = if (match.user.category == UserCategory.ELDERLY) PeachContainer else SageContainer)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(match.user.name, style = MaterialTheme.typography.titleMedium)
                                val ageText = if (match.user.privacy.showAge) " • ${match.user.age}" else ""
                                val areaText = if (match.user.privacy.showLocationArea) " • ${match.user.locationArea}" else ""
                                Text("${match.user.category.label}$ageText$areaText", style = MaterialTheme.typography.bodyMedium)
                                if (match.user.verified) VerifiedBadge()
                            }
                            Surface(color = SageContainer, shape = MaterialTheme.shapes.small) {
                                Text(
                                    "${match.percent}% match",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = SoftSage, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(match.user.bio, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(6.dp))
                        match.reasons.take(2).forEach { reason ->
                            Text("• $reason", color = SoftSage, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (match.sharedInterests.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                match.sharedInterests.forEach { tag ->
                                    Surface(color = SageContainer, shape = MaterialTheme.shapes.small) {
                                        Text(tag, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall, color = DeepNavy)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        when (existing?.status) {
                            ConnectionStatus.ACCEPTED -> PrimaryActionButton("Open Chat", onClick = { vm.activeChatConnectionId = existing.id })
                            ConnectionStatus.PENDING -> OutlinedButton(
                                onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) { Text(if (existing.requestedBy == me.id) "Request Pending" else "Respond in Connections") }
                            else -> PrimaryActionButton("Send Connection Request", onClick = { vm.sendConnectionRequest(match.user.id) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { reportTarget = match.user }) { Text("Report") }
                            TextButton(onClick = { vm.blockUser(match.user.id) }) { Text("Block", color = DangerRed) }
                        }
                    }
                }
            }
        } else {
            val mentors = vm.verifiedMentors()
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (mentors.isEmpty()) {
                    item { CareCard { Text("No verified mentors available yet.") } }
                }
                items(mentors, key = { it.first.id }) { (user, profile) ->
                    CareCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            InitialAvatar(user.name, background = SageContainer)
                            Column {
                                Text(user.name, style = MaterialTheme.typography.titleMedium)
                                VerifiedBadge("Verified Mentor")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(profile.experience, style = MaterialTheme.typography.bodyLarge)
                        Text("Education: ${profile.education}", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            profile.expertise.forEach { tag ->
                                Surface(color = SageContainer, shape = MaterialTheme.shapes.small) {
                                    Text(tag, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall, color = DeepNavy)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        val existingReq = vm.myMentorshipRequests().find { it.mentorId == user.id && it.menteeId == me.id }
                        if (me.category == UserCategory.YOUNG) {
                            if (existingReq != null && existingReq.status != RequestStatus.DECLINED) {
                                OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                    Text("Mentorship ${existingReq.status.name}")
                                }
                            } else {
                                PrimaryActionButton("Request Mentorship", onClick = { mentorshipTarget = user })
                            }
                        } else {
                            Text("Mentorship requests are available for Young Adult accounts.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    reportTarget?.let { target ->
        ReportDialog(
            targetLabel = target.name,
            targetType = ReportTargetType.USER,
            onDismiss = { reportTarget = null },
            onSubmit = { reason ->
                vm.report(ReportTargetType.USER, target.id, reason)
                reportTarget = null
            }
        )
    }

    mentorshipTarget?.let { mentor ->
        AlertDialog(
            onDismissRequest = { mentorshipGoal = ""; mentorshipTarget = null },
            title = { Text("Request Mentorship from ${mentor.name}") },
            text = {
                OutlinedTextField(
                    value = mentorshipGoal,
                    onValueChange = { mentorshipGoal = it },
                    label = { Text("What guidance are you seeking?") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )
            },
            confirmButton = {
                Button(onClick = {
                    vm.sendMentorshipRequest(mentor.id, mentorshipGoal)
                    mentorshipGoal = ""
                    mentorshipTarget = null
                }) { Text("Send Request") }
            },
            dismissButton = { TextButton(onClick = { mentorshipGoal = ""; mentorshipTarget = null }) { Text("Cancel") } }
        )
    }
}
