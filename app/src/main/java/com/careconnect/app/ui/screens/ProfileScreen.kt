package com.careconnect.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.careconnect.app.domain.UserCategory
import com.careconnect.app.ui.*
import com.careconnect.app.ui.theme.DangerRed
import com.careconnect.app.ui.theme.SageContainer

@Composable
fun ProfileScreen(vm: AppViewModel) {
    val me = vm.currentUser ?: return
    var bio by remember(me.id) { mutableStateOf(me.bio) }
    var area by remember(me.id) { mutableStateOf(me.locationArea) }
    var showAge by remember(me.id) { mutableStateOf(me.privacy.showAge) }
    var showArea by remember(me.id) { mutableStateOf(me.privacy.showLocationArea) }
    var allowFriends by remember(me.id) { mutableStateOf(me.privacy.allowFriendSuggestions) }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Profile & Safety", style = MaterialTheme.typography.headlineMedium)

        CareCard(containerColor = SageContainer) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InitialAvatar(me.name, sizeDp = 56)
                Column {
                    Text(me.name, style = MaterialTheme.typography.titleLarge)
                    Text("${me.category.label} • Age ${me.age}", style = MaterialTheme.typography.bodyMedium)
                    if (me.verified) VerifiedBadge()
                }
            }
        }

        CareCard {
            Text("Edit Profile", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(bio, { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(area, { area = it }, label = { Text("City / general area") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .toggleable(value = showAge, onValueChange = { showAge = it }, role = Role.Switch)
            ) {
                Text("Show my age", modifier = Modifier.weight(1f))
                Switch(checked = showAge, onCheckedChange = null)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .toggleable(value = showArea, onValueChange = { showArea = it }, role = Role.Switch)
            ) {
                Text("Show general area", modifier = Modifier.weight(1f))
                Switch(checked = showArea, onCheckedChange = null)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .toggleable(value = allowFriends, onValueChange = { allowFriends = it }, role = Role.Switch)
            ) {
                Text("Allow friend suggestions", modifier = Modifier.weight(1f))
                Switch(checked = allowFriends, onCheckedChange = null)
            }
            Spacer(Modifier.height(10.dp))
            PrimaryActionButton("Save Changes", onClick = {
                vm.updateProfile(
                    bio, area,
                    me.privacy.copy(showAge = showAge, showLocationArea = showArea, allowFriendSuggestions = allowFriends)
                )
            })
        }

        CareCard {
            Text("Safety Centre", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text("• Never share OTPs, passwords, bank/UPI details, or send money.", style = MaterialTheme.typography.bodyMedium)
            Text("• Keep conversations inside CareConnect until you feel comfortable.", style = MaterialTheme.typography.bodyMedium)
            Text("• Use Report or Block anytime inside a profile or chat.", style = MaterialTheme.typography.bodyMedium)
        }

        if (me.category == UserCategory.ADMIN) {
            PrimaryActionButton("Open Admin Moderation Console", onClick = { vm.showAdmin = true })
        }

        OutlinedButton(
            onClick = { vm.logout() },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
        ) { Text("Log Out / Switch Demo Account") }

        TextButton(
            onClick = { confirmDelete = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) { Text("Delete My Account", color = DangerRed) }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete Account?") },
            text = { Text("This permanently removes your profile, connections, and stories from this session.") },
            confirmButton = {
                Button(
                    onClick = { confirmDelete = false; vm.deleteAccount() },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}
