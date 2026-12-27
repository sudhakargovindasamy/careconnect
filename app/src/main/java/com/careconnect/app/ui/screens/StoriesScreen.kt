package com.careconnect.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.careconnect.app.domain.CatalogOptions
import com.careconnect.app.domain.ReportTargetType
import com.careconnect.app.domain.Story
import com.careconnect.app.ui.*
import com.careconnect.app.ui.theme.SoftSage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoriesScreen(vm: AppViewModel) {
    var selectedTheme by remember { mutableStateOf<String?>(null) }
    var showComposer by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var theme by remember { mutableStateOf(CatalogOptions.storyThemes.first()) }
    var reportStory by remember { mutableStateOf<Story?>(null) }

    val stories = vm.publishedStories(selectedTheme)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = { vm.showStories = false }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Stories Across Generations", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = { showComposer = true }) {
                Icon(Icons.Default.Add, contentDescription = "Write story", tint = SoftSage)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(selected = selectedTheme == null, onClick = { selectedTheme = null }, label = { Text("All") })
            }
            items(CatalogOptions.storyThemes) { t ->
                FilterChip(
                    selected = selectedTheme == t,
                    onClick = { selectedTheme = if (selectedTheme == t) null else t },
                    label = { Text(t) }
                )
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(stories, key = { it.id }) { story ->
                CareCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(story.theme, color = SoftSage, fontWeight = FontWeight.SemiBold)
                        Text(story.authorCategory.label, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(story.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(story.body, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("By ${story.authorName}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        TextButton(onClick = { reportStory = story }) { Text("Report") }
                    }
                }
            }
        }
    }

    if (showComposer) {
        AlertDialog(
            onDismissRequest = { title = ""; body = ""; theme = CatalogOptions.storyThemes.first(); showComposer = false },
            title = { Text("Share a Story") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(body, { body = it }, label = { Text("Your memory or lesson") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CatalogOptions.storyThemes.forEach { t ->
                            FilterChip(selected = theme == t, onClick = { theme = t }, label = { Text(t) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (vm.publishStory(title, body, theme)) {
                        title = ""
                        body = ""
                        theme = CatalogOptions.storyThemes.first()
                        showComposer = false
                    }
                }) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { title = ""; body = ""; theme = CatalogOptions.storyThemes.first(); showComposer = false }) { Text("Cancel") } }
        )
    }

    reportStory?.let { story ->
        ReportDialog(
            targetLabel = "story",
            targetType = ReportTargetType.STORY,
            onDismiss = { reportStory = null },
            onSubmit = { reason ->
                vm.report(ReportTargetType.STORY, story.id, reason)
                reportStory = null
            }
        )
    }
}
