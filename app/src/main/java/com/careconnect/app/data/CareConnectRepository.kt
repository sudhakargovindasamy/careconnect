package com.careconnect.app.data

import com.careconnect.app.domain.*

interface CareConnectRepository {
    val users: List<UserProfile>
    val preferences: Map<String, MatchPreferences>
    val connections: List<Connection>
    val messages: List<ChatMessage>
    val mentors: List<MentorProfile>
    val mentorshipRequests: List<MentorshipRequest>
    val stories: List<Story>
    val reports: List<Report>
    val blocks: List<BlockRecord>

    fun registerUser(user: UserProfile, prefs: MatchPreferences, mentorProfile: MentorProfile? = null): UserProfile
    fun updateUser(user: UserProfile)
    fun updatePreferences(prefs: MatchPreferences)
    fun deleteUser(userId: String)

    fun sendConnectionRequest(fromId: String, toId: String): Result<Connection>
    fun respondToConnection(connectionId: String, actorId: String, accept: Boolean): Result<Connection>
    fun removeConnection(connectionId: String, actorId: String): Result<Unit>
    fun toggleFavourite(connectionId: String, userId: String)

    fun sendMessage(connectionId: String, senderId: String, type: MessageType, content: String): Result<ChatMessage>

    fun sendMentorshipRequest(mentorId: String, menteeId: String, goal: String): Result<MentorshipRequest>
    fun respondToMentorshipRequest(requestId: String, mentorId: String, accept: Boolean): Result<MentorshipRequest>

    fun addStory(story: Story): Story
    fun blockUser(blockerId: String, blockedId: String)
    fun unblockUser(blockerId: String, blockedId: String)
    fun submitReport(reporterId: String, targetType: ReportTargetType, targetId: String, reason: String): Report

    // Admin actions
    fun setAccountStatus(adminId: String, targetUserId: String, status: AccountStatus): Result<Unit>
    fun setMentorVerification(adminId: String, mentorId: String, status: VerificationStatus): Result<Unit>
    fun setStoryStatus(adminId: String, storyId: String, status: StoryStatus): Result<Unit>
    fun resolveReport(adminId: String, reportId: String, actionTaken: String): Result<Unit>
}
