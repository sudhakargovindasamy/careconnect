package com.careconnect.app.domain

enum class UserCategory(val label: String) {
    ELDERLY("Elderly / Parent"),
    YOUNG("Young Adult"),
    MENTOR("Mentor"),
    ADMIN("Administrator")
}

enum class AccountStatus { ACTIVE, SUSPENDED }
enum class ConnectionStatus { PENDING, ACCEPTED, DECLINED, REMOVED }
enum class MessageType { TEXT, VOICE }
enum class VerificationStatus { PENDING, APPROVED, REJECTED }
enum class RequestStatus { PENDING, ACCEPTED, DECLINED }
enum class StoryVisibility { PUBLIC, CONNECTIONS }
enum class StoryStatus { PUBLISHED, HIDDEN, REMOVED }
enum class ReportTargetType { USER, MESSAGE, STORY }
enum class ReportStatus { OPEN, REVIEWED, RESOLVED }

data class PrivacySettings(
    val showAge: Boolean = true,
    val showLocationArea: Boolean = true,
    val allowFriendSuggestions: Boolean = true
)

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val category: UserCategory,
    val age: Int,
    val dateOfBirth: String, // ISO yyyy-MM-dd
    val verified: Boolean,
    val bio: String,
    val locationArea: String, // general area only, never exact GPS
    val languages: Set<String> = setOf("English"),
    val privacy: PrivacySettings = PrivacySettings(),
    val status: AccountStatus = AccountStatus.ACTIVE
)

data class MatchPreferences(
    val userId: String,
    val purposes: Set<String> = emptySet(),
    val interests: Set<String> = emptySet(),
    val personalityTraits: Set<String> = emptySet(),
    val conversationStyle: String = "Text & Voice",
    val availability: Set<String> = emptySet(),
    val ageRangeMin: Int = 18,
    val ageRangeMax: Int = 99,
    val languages: Set<String> = setOf("English")
)

data class MatchResult(
    val user: UserProfile,
    val preferences: MatchPreferences,
    val score: Double, // 0.0..1.0
    val reasons: List<String>,
    val sharedInterests: Set<String>
) {
    val percent: Int get() = (score * 100).toInt().coerceIn(0, 100)
}

data class Connection(
    val id: String,
    val userA: String,
    val userB: String,
    val requestedBy: String,
    val status: ConnectionStatus,
    val requestedAt: Long,
    val acceptedAt: Long? = null,
    val favourites: Set<String> = emptySet()
) {
    fun otherUserId(me: String): String = if (userA == me) userB else userA
    fun involves(userId: String): Boolean = userA == userId || userB == userId
}

data class ChatMessage(
    val id: String,
    val connectionId: String,
    val senderId: String,
    val type: MessageType,
    val content: String,
    val sentAt: Long,
    val readAt: Long? = null,
    val scamWarning: String? = null
)

data class MentorProfile(
    val userId: String,
    val expertise: List<String>,
    val experience: String,
    val education: String,
    val verificationStatus: VerificationStatus
)

data class MentorshipRequest(
    val id: String,
    val mentorId: String,
    val menteeId: String,
    val goal: String,
    val status: RequestStatus,
    val createdAt: Long
)

data class Story(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorCategory: UserCategory,
    val title: String,
    val body: String,
    val theme: String,
    val visibility: StoryVisibility = StoryVisibility.PUBLIC,
    val status: StoryStatus = StoryStatus.PUBLISHED,
    val createdAt: Long
)

data class Report(
    val id: String,
    val reporterId: String,
    val targetType: ReportTargetType,
    val targetId: String,
    val reason: String,
    val status: ReportStatus = ReportStatus.OPEN,
    val actionTaken: String? = null,
    val reviewedBy: String? = null,
    val createdAt: Long
)

data class BlockRecord(
    val blockerId: String,
    val blockedId: String,
    val createdAt: Long
)

object CatalogOptions {
    val interests = listOf(
        "Music", "Gardening", "Cooking", "Reading", "Walking",
        "History", "Art", "Chess", "Technology", "Travel",
        "Sharing Experiences", "Learning Life Experiences", "Photography"
    )
    val purposes = listOf(
        "Companionship", "Conversation", "Guidance", "Hobby Sharing", "Friendship", "Storytelling"
    )
    val personalityTraits = listOf("Calm", "Warm", "Talkative", "Humorous", "Reflective", "Listener")
    val conversationStyles = listOf("Text", "Voice notes", "Text & Voice", "Slow & thoughtful")
    val availabilitySlots = listOf("Mornings", "Afternoons", "Evenings", "Weekends")
    val languages = listOf("English", "Tamil", "Hindi", "Telugu", "Malayalam", "Kannada")
    val storyThemes = listOf("Childhood", "Life Lesson", "Achievement", "Tradition", "Gratitude")
    val reportReasons = listOf(
        "Money / scam request",
        "Fake or misleading profile",
        "Harassment or disrespect",
        "Inappropriate content",
        "Spam"
    )
    val dailyConversationStarters = listOf(
        "What song instantly takes you back to your happiest memory?",
        "What small habit has made your mornings better lately?",
        "If you could teach one skill in 10 minutes, what would it be?",
        "What is a simple recipe or meal that reminds you of home?",
        "What advice would you give your 20-year-old self today?"
    )
}
