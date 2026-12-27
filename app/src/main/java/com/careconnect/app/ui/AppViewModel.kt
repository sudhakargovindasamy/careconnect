package com.careconnect.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.careconnect.app.data.CareConnectRepository
import com.careconnect.app.data.InMemoryRepository
import com.careconnect.app.domain.*
import java.util.UUID

enum class AppTab(val label: String) {
    HOME("Home"),
    DISCOVER("Discover"),
    CONNECTIONS("Connections"),
    MESSAGES("Messages"),
    PROFILE("Profile")
}

class AppViewModel(
    private val repo: CareConnectRepository = InMemoryRepository()
) : ViewModel() {

    var currentUser by mutableStateOf<UserProfile?>(null)
        private set

    var activeTab by mutableStateOf(AppTab.HOME)
    var discoverSubMode by mutableIntStateOf(0) // 0=Matches, 1=Friends, 2=Mentors
    var activeChatConnectionId by mutableStateOf<String?>(null)
    var showStories by mutableStateOf(false)
    var showAdmin by mutableStateOf(false)
    var snackbarMessage by mutableStateOf<String?>(null)

    // Snapshot counter to trigger Compose recomposition after repository mutations
    var dataVersion by mutableIntStateOf(0)
        private set

    private fun refresh(message: String? = null) {
        dataVersion++
        currentUser?.let { me ->
            currentUser = repo.users.find { it.id == me.id }
        }
        if (message != null) snackbarMessage = message
    }

    fun clearSnackbar() { snackbarMessage = null }

    fun allUsers(): List<UserProfile> { dataVersion; return repo.users }
    fun userById(id: String): UserProfile? { dataVersion; return repo.users.find { it.id == id } }
    fun myPreferences(): MatchPreferences? {
        dataVersion
        val id = currentUser?.id ?: return null
        return repo.preferences[id]
    }

    fun loginAsDemo(userId: String) {
        val user = repo.users.find { it.id == userId } ?: return
        if (user.status == AccountStatus.SUSPENDED) {
            snackbarMessage = "This account is suspended. Contact moderation."
            return
        }
        currentUser = user
        activeTab = AppTab.HOME
        showAdmin = user.category == UserCategory.ADMIN
        showStories = false
        activeChatConnectionId = null
        refresh("Signed in as ${user.name}")
    }

    fun loginWithEmail(email: String): Boolean {
        val user = repo.users.find { it.email.equals(email.trim(), ignoreCase = true) }
        if (user == null) {
            snackbarMessage = "No account found for that email."
            return false
        }
        if (user.status == AccountStatus.SUSPENDED) {
            snackbarMessage = "This account is suspended."
            return false
        }
        currentUser = user
        activeTab = AppTab.HOME
        showAdmin = user.category == UserCategory.ADMIN
        showStories = false
        activeChatConnectionId = null
        refresh("Welcome back, ${user.name}")
        return true
    }

    fun register(
        name: String,
        email: String,
        phone: String,
        isoDob: String,
        category: UserCategory,
        locationArea: String,
        bio: String,
        interests: Set<String>,
        purposes: Set<String>,
        availability: Set<String>,
        languages: Set<String>,
        expertise: String = ""
    ): Boolean {
        val age = Validators.calculateAge(isoDob)
        if (name.isBlank()) { snackbarMessage = "Enter your full name."; return false }
        if (!Validators.isValidEmail(email)) { snackbarMessage = "Enter a valid email address."; return false }
        if (!Validators.isValidPhone(phone)) { snackbarMessage = "Enter a valid 10-digit mobile number."; return false }
        if (age == null || age < Validators.MIN_ADULT_AGE) {
            snackbarMessage = "CareConnect direct connections require users to be 18+."
            return false
        }
        val id = "u_${UUID.randomUUID().toString().take(8)}"
        val user = UserProfile(
            id = id, name = name.trim(), email = email.trim(), phone = phone.trim(),
            category = category, age = age, dateOfBirth = isoDob.trim(), verified = true,
            bio = bio.trim().ifBlank { "Looking forward to meaningful intergenerational conversations." },
            locationArea = locationArea.trim().ifBlank { "India" },
            languages = languages.ifEmpty { setOf("English") }
        )
        val prefs = MatchPreferences(
            userId = id,
            purposes = purposes.ifEmpty { setOf("Companionship", "Conversation") },
            interests = interests.ifEmpty { setOf("Music", "Reading") },
            personalityTraits = setOf("Warm", "Calm"),
            availability = availability.ifEmpty { setOf("Evenings") },
            languages = languages.ifEmpty { setOf("English") }
        )
        val mentor = if (category == UserCategory.MENTOR) {
            MentorProfile(
                userId = id,
                expertise = expertise.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("Life Guidance") },
                experience = bio.trim(),
                education = "Verified via admin review",
                verificationStatus = VerificationStatus.PENDING
            )
        } else null
        currentUser = repo.registerUser(user, prefs, mentor)
        activeTab = AppTab.HOME
        showAdmin = false
        showStories = false
        activeChatConnectionId = null
        refresh("Account created and verified!")
        return true
    }

    fun logout() {
        currentUser = null
        activeChatConnectionId = null
        showAdmin = false
        showStories = false
    }

    fun updateProfile(bio: String, locationArea: String, privacy: PrivacySettings) {
        val me = currentUser ?: return
        repo.updateUser(me.copy(bio = bio.trim(), locationArea = locationArea.trim(), privacy = privacy))
        refresh("Profile updated.")
    }

    fun updatePreferences(prefs: MatchPreferences) {
        repo.updatePreferences(prefs)
        refresh("Matching preferences updated.")
    }

    fun deleteAccount() {
        val me = currentUser ?: return
        repo.deleteUser(me.id)
        dataVersion++
        logout()
        snackbarMessage = "Account deleted."
    }

    // Matching
    fun rankedMatches(friendMode: Boolean = false, interestFilter: String? = null): List<MatchResult> {
        dataVersion
        val me = currentUser ?: return emptyList()
        val myPrefs = repo.preferences[me.id] ?: MatchPreferences(me.id)
        return MatchScorer.rankMatches(
            me = me,
            myPrefs = myPrefs,
            candidates = repo.users,
            allPrefs = repo.preferences,
            blocks = repo.blocks,
            friendMode = friendMode
        ).let { list ->
            if (interestFilter.isNullOrBlank()) list
            else list.filter { interestFilter in it.preferences.interests }
        }
    }

    // Connections
    fun myConnections(): List<Connection> {
        dataVersion
        val me = currentUser ?: return emptyList()
        return repo.connections.filter { it.involves(me.id) }.sortedByDescending { it.requestedAt }
    }

    fun connectionWith(otherUserId: String): Connection? {
        dataVersion
        val me = currentUser ?: return null
        return repo.connections.find {
            it.involves(me.id) && it.involves(otherUserId) &&
                it.status in listOf(ConnectionStatus.PENDING, ConnectionStatus.ACCEPTED)
        }
    }

    fun sendConnectionRequest(toUserId: String) {
        val me = currentUser ?: return
        repo.sendConnectionRequest(me.id, toUserId)
            .onSuccess { refresh("Connection request sent.") }
            .onFailure { snackbarMessage = it.message }
    }

    fun respondToConnection(connectionId: String, accept: Boolean) {
        val me = currentUser ?: return
        repo.respondToConnection(connectionId, me.id, accept)
            .onSuccess { refresh(if (accept) "Connected! Messaging unlocked." else "Request declined.") }
            .onFailure { snackbarMessage = it.message }
    }

    fun removeConnection(connectionId: String) {
        val me = currentUser ?: return
        repo.removeConnection(connectionId, me.id)
            .onSuccess {
                if (activeChatConnectionId == connectionId) activeChatConnectionId = null
                refresh("Connection removed.")
            }
            .onFailure { snackbarMessage = it.message }
    }

    fun toggleFavourite(connectionId: String) {
        val me = currentUser ?: return
        repo.toggleFavourite(connectionId, me.id)
        refresh()
    }

    // Messaging
    fun messagesFor(connectionId: String): List<ChatMessage> {
        dataVersion
        return repo.messages.filter { it.connectionId == connectionId }.sortedBy { it.sentAt }
    }

    fun sendMessage(connectionId: String, content: String, type: MessageType = MessageType.TEXT): Boolean {
        val me = currentUser ?: return false
        var ok = false
        repo.sendMessage(connectionId, me.id, type, content)
            .onSuccess { msg ->
                ok = true
                refresh(msg.scamWarning?.let { "Safety warning: $it" })
            }
            .onFailure { snackbarMessage = it.message }
        return ok
    }

    // Mentorship
    fun verifiedMentors(): List<Pair<UserProfile, MentorProfile>> {
        dataVersion
        return repo.mentors
            .filter { it.verificationStatus == VerificationStatus.APPROVED }
            .mapNotNull { mp -> repo.users.find { it.id == mp.userId && it.status == AccountStatus.ACTIVE }?.to(mp) }
    }

    fun allMentors(): List<Pair<UserProfile, MentorProfile>> {
        dataVersion
        return repo.mentors.mapNotNull { mp -> repo.users.find { it.id == mp.userId }?.to(mp) }
    }

    fun myMentorshipRequests(): List<MentorshipRequest> {
        dataVersion
        val me = currentUser ?: return emptyList()
        return repo.mentorshipRequests.filter { it.mentorId == me.id || it.menteeId == me.id }
    }

    fun sendMentorshipRequest(mentorId: String, goal: String) {
        val me = currentUser ?: return
        repo.sendMentorshipRequest(mentorId, me.id, goal)
            .onSuccess { refresh("Mentorship request sent.") }
            .onFailure { snackbarMessage = it.message }
    }

    fun respondToMentorshipRequest(requestId: String, accept: Boolean) {
        val me = currentUser ?: return
        repo.respondToMentorshipRequest(requestId, me.id, accept)
            .onSuccess { refresh(if (accept) "Mentorship accepted." else "Mentorship declined.") }
            .onFailure { snackbarMessage = it.message }
    }

    // Stories
    fun publishedStories(themeFilter: String? = null): List<Story> {
        dataVersion
        return repo.stories
            .filter { it.status == StoryStatus.PUBLISHED }
            .filter { themeFilter.isNullOrBlank() || it.theme == themeFilter }
    }

    fun allStories(): List<Story> { dataVersion; return repo.stories }

    fun publishStory(title: String, body: String, theme: String): Boolean {
        val me = currentUser ?: return false
        if (title.isBlank() || body.isBlank()) {
            snackbarMessage = "Enter both a title and your story."
            return false
        }
        repo.addStory(
            Story(
                id = "s_${UUID.randomUUID().toString().take(8)}",
                authorId = me.id, authorName = me.name, authorCategory = me.category,
                title = title.trim(), body = body.trim(), theme = theme,
                createdAt = System.currentTimeMillis()
            )
        )
        refresh("Story shared across generations!")
        return true
    }

    // Safety
    fun report(targetType: ReportTargetType, targetId: String, reason: String) {
        val me = currentUser ?: return
        repo.submitReport(me.id, targetType, targetId, reason)
        refresh("Report submitted to moderation team.")
    }

    fun blockUser(targetUserId: String) {
        val me = currentUser ?: return
        repo.blockUser(me.id, targetUserId)
        activeChatConnectionId = null
        refresh("User blocked. They can no longer find, request, or message you.")
    }

    // Admin
    fun allReports(): List<Report> { dataVersion; return repo.reports }

    fun toggleUserSuspension(targetUserId: String) {
        val me = currentUser ?: return
        val target = repo.users.find { it.id == targetUserId } ?: return
        val next = if (target.status == AccountStatus.ACTIVE) AccountStatus.SUSPENDED else AccountStatus.ACTIVE
        repo.setAccountStatus(me.id, targetUserId, next)
            .onSuccess { refresh("${target.name} set to ${next.name}.") }
            .onFailure { snackbarMessage = it.message }
    }

    fun verifyMentor(mentorId: String, approve: Boolean) {
        val me = currentUser ?: return
        repo.setMentorVerification(me.id, mentorId, if (approve) VerificationStatus.APPROVED else VerificationStatus.REJECTED)
            .onSuccess { refresh(if (approve) "Mentor approved." else "Mentor rejected.") }
            .onFailure { snackbarMessage = it.message }
    }

    fun moderateStory(storyId: String, status: StoryStatus) {
        val me = currentUser ?: return
        repo.setStoryStatus(me.id, storyId, status)
            .onSuccess { refresh("Story updated to ${status.name}.") }
            .onFailure { snackbarMessage = it.message }
    }

    fun resolveReport(reportId: String, actionTaken: String) {
        val me = currentUser ?: return
        repo.resolveReport(me.id, reportId, actionTaken)
            .onSuccess { refresh("Report resolved.") }
            .onFailure { snackbarMessage = it.message }
    }

    fun dailyStarter(): String {
        val idx = (System.currentTimeMillis() / 86_400_000L % CatalogOptions.dailyConversationStarters.size).toInt()
        return CatalogOptions.dailyConversationStarters[idx]
    }
}
