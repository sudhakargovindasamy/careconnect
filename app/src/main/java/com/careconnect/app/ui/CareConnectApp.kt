package com.careconnect.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careconnect.app.domain.UserCategory
import com.careconnect.app.ui.screens.*
import com.careconnect.app.ui.theme.CardWhite
import com.careconnect.app.ui.theme.SoftSage
import com.careconnect.app.ui.theme.WarmCream

@Composable
fun CareConnectApp(vm: AppViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    val msg = vm.snackbarMessage
    LaunchedEffect(msg) {
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    val user = vm.currentUser

    Scaffold(
        containerColor = WarmCream,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (user != null && vm.activeChatConnectionId == null && !vm.showStories && !vm.showAdmin) {
                NavigationBar(containerColor = CardWhite, tonalElevation = 2.dp) {
                    AppTab.entries.forEach { tab ->
                        val icon = when (tab) {
                            AppTab.HOME -> Icons.Default.Home
                            AppTab.DISCOVER -> Icons.Default.Explore
                            AppTab.CONNECTIONS -> Icons.Default.People
                            AppTab.MESSAGES -> Icons.AutoMirrored.Filled.Chat
                            AppTab.PROFILE -> Icons.Default.Person
                        }
                        NavigationBarItem(
                            selected = vm.activeTab == tab,
                            onClick = { vm.activeTab = tab },
                            icon = { Icon(icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SoftSage,
                                selectedTextColor = SoftSage
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                user == null -> AuthFlowScreen(vm)
                vm.showAdmin && user.category == UserCategory.ADMIN -> {
                    BackHandler { vm.showAdmin = false }
                    AdminScreen(vm)
                }
                vm.showStories -> {
                    BackHandler { vm.showStories = false }
                    StoriesScreen(vm)
                }
                vm.activeChatConnectionId != null -> {
                    BackHandler { vm.activeChatConnectionId = null }
                    ChatScreen(vm, vm.activeChatConnectionId!!)
                }
                else -> when (vm.activeTab) {
                    AppTab.HOME -> HomeScreen(vm)
                    AppTab.DISCOVER -> DiscoverScreen(vm)
                    AppTab.CONNECTIONS -> ConnectionsScreen(vm)
                    AppTab.MESSAGES -> ConversationListScreen(vm)
                    AppTab.PROFILE -> ProfileScreen(vm)
                }
            }
        }
    }
}
