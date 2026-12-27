package com.careconnect.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.careconnect.app.domain.CatalogOptions
import com.careconnect.app.domain.UserCategory
import com.careconnect.app.ui.AppViewModel
import com.careconnect.app.ui.CareCard
import com.careconnect.app.ui.PrimaryActionButton
import com.careconnect.app.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthFlowScreen(vm: AppViewModel) {
    var mode by remember { mutableStateOf("welcome") } // welcome | login | signup
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("1998-05-15") }
    var area by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var expertise by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(UserCategory.YOUNG) }
    var selectedInterests by remember { mutableStateOf(setOf("Music", "Gardening")) }
    var selectedPurposes by remember { mutableStateOf(setOf("Companionship", "Conversation")) }
    var selectedAvailability by remember { mutableStateOf(setOf("Evenings")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("CareConnect", style = MaterialTheme.typography.headlineMedium, color = SoftSage)
        Text(
            "Connecting Generations. Creating Belonging.",
            style = MaterialTheme.typography.bodyLarge,
            color = MutedSlate
        )

        when (mode) {
            "welcome" -> {
                CareCard(containerColor = SageContainer) {
                    Text("Two people. Two generations. One meaningful connection.", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Safe, verified companionship and mentorship with mutual consent. Adults 18+ only. No swipe cards or popularity scores.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                PrimaryActionButton("Create Account", onClick = { mode = "signup" })
                OutlinedButton(
                    onClick = { mode = "login" },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) { Text("Sign In with Email") }

                Spacer(Modifier.height(8.dp))
                Text("Try Demo Accounts", style = MaterialTheme.typography.titleMedium)
                CareCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Triple("u_meera", "Meera Iyer (64 • Elderly)", "Music, gardening, evening chats"),
                            Triple("u_arjun", "Arjun Nair (21 • Young)", "Student seeking guidance & music"),
                            Triple("u_mentor_rao", "Dr. Ananya Rao (Mentor)", "Verified career mentor"),
                            Triple("u_admin", "Admin Moderator", "Reports, verification & safety queue")
                        ).forEach { (id, title, subtitle) ->
                            OutlinedButton(
                                onClick = { vm.loginAsDemo(id) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(title, fontWeight = FontWeight.SemiBold, color = DeepNavy)
                                    Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            "login" -> {
                CareCard {
                    Text("Sign In", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("Email address") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    PrimaryActionButton("Sign In", onClick = { vm.loginWithEmail(email) })
                    TextButton(onClick = { mode = "welcome" }, modifier = Modifier.fillMaxWidth()) {
                        Text("Back")
                    }
                }
            }

            "signup" -> {
                CareCard {
                    Text("Create Your Profile (18+)", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))

                    Text("I am joining as:", fontWeight = FontWeight.Medium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(UserCategory.ELDERLY, UserCategory.YOUNG, UserCategory.MENTOR).forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat.label) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(name, { name = it }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(phone, { phone = it }, label = { Text("Mobile number") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(dob, { dob = it }, label = { Text("Date of birth (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(area, { area = it }, label = { Text("City / area (never exact address)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(bio, { bio = it }, label = { Text("Short bio") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)

                    if (category == UserCategory.MENTOR) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            expertise, { expertise = it },
                            label = { Text("Mentor expertise (comma separated)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Interests", fontWeight = FontWeight.Medium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CatalogOptions.interests.take(8).forEach { tag ->
                            FilterChip(
                                selected = tag in selectedInterests,
                                onClick = {
                                    selectedInterests = if (tag in selectedInterests) selectedInterests - tag else selectedInterests + tag
                                },
                                label = { Text(tag) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("Purpose", fontWeight = FontWeight.Medium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CatalogOptions.purposes.forEach { tag ->
                            FilterChip(
                                selected = tag in selectedPurposes,
                                onClick = {
                                    selectedPurposes = if (tag in selectedPurposes) selectedPurposes - tag else selectedPurposes + tag
                                },
                                label = { Text(tag) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("Availability", fontWeight = FontWeight.Medium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CatalogOptions.availabilitySlots.forEach { slot ->
                            FilterChip(
                                selected = slot in selectedAvailability,
                                onClick = {
                                    selectedAvailability = if (slot in selectedAvailability) selectedAvailability - slot else selectedAvailability + slot
                                },
                                label = { Text(slot) }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    PrimaryActionButton("Register & Verify", onClick = {
                        vm.register(
                            name, email, phone, dob, category, area, bio,
                            selectedInterests, selectedPurposes, selectedAvailability,
                            setOf("English"), expertise
                        )
                    })
                    TextButton(onClick = { mode = "welcome" }, modifier = Modifier.fillMaxWidth()) {
                        Text("Back")
                    }
                }
            }
        }
    }
}
