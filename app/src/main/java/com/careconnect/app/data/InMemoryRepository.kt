package com.careconnect.app.data

import com.careconnect.app.domain.*
import java.util.UUID

/**
 * In-memory seeded repository so CareConnect runs out of the box without Firebase keys.
 * shortcut: data resets on app restart; swap with FirestoreRepository implementing CareConnectRepository for production.
 */
class InMemoryRepository : CareConnectRepository {
    private val _users = mutableListOf<UserProfile>()
    private val _preferences = mutableMapOf<String, MatchPreferences>()
    private val _connections = mutableListOf<Connection>()
    private val _messages = mutableListOf<ChatMessage>()
    private val _mentors = mutableListOf<MentorProfile>()
    private val _mentorshipRequests = mutableListOf<MentorshipRequest>()
    private val _stories = mutableListOf<Story>()
    private val _reports = mutableListOf<Report>()
    private val _blocks = mutableListOf<BlockRecord>()

    override val users: List<UserProfile> get() = _users.toList()
    override val preferences: Map<String, MatchPreferences> get() = _preferences.toMap()
    override val connections: List<Connection> get() = _connections.toList()
    override val messages: List<ChatMessage> get() = _messages.toList()
    override val mentors: List<MentorProfile> get() = _mentors.toList()
    override val mentorshipRequests: List<MentorshipRequest> get() = _mentorshipRequests.toList()
    override val stories: List<Story> get() = _stories.toList()
    override val reports: List<Report> get() = _reports.toList()
    override val blocks: List<BlockRecord> get() = _blocks.toList()

    init {
        seed()
    }

    private fun seed() {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L

        val meera = UserProfile(
            id = "u_meera", name = "Meera Iyer", email = "meera@example.com", phone = "9876543210",
            category = UserCategory.ELDERLY, age = 64, dateOfBirth = "1962-05-12", verified = true,
            bio = "Retired music teacher who loves terrace gardening and warm evening chats.",
            locationArea = "Chennai, Adyar", languages = setOf("English", "Tamil")
        )
        val arjun = UserProfile(
            id = "u_arjun", name = "Arjun Nair", email = "arjun@example.com", phone = "9876543211",
            category = UserCategory.YOUNG, age = 21, dateOfBirth = "2005-03-08", verified = true,
            bio = "Final-year student learning guitar, urban gardening, and life perspective.",
            locationArea = "Chennai, Velachery", languages = setOf("English", "Tamil")
        )
        val sundaram = UserProfile(
            id = "u_sundaram", name = "Sundaram Rao", email = "sundaram@example.com", phone = "9876543212",
            category = UserCategory.ELDERLY, age = 71, dateOfBirth = "1955-08-20", verified = true,
            bio = "Former civil engineer, chess enthusiast, and storyteller.",
            locationArea = "Bengaluru, Jayanagar", languages = setOf("English", "Hindi", "Kannada")
        )
        val kavya = UserProfile(
            id = "u_kavya", name = "Kavya Menon", email = "kavya@example.com", phone = "9876543213",
            category = UserCategory.YOUNG, age = 24, dateOfBirth = "2002-11-15", verified = true,
            bio = "Designer seeking calm conversations, book recommendations, and cooking tips.",
            locationArea = "Kochi, Panampilly", languages = setOf("English", "Malayalam")
        )
        val drRao = UserProfile(
            id = "u_mentor_rao", name = "Dr. Ananya Rao", email = "ananya.rao@example.com", phone = "9876543214",
            category = UserCategory.MENTOR, age = 56, dateOfBirth = "1970-01-25", verified = true,
            bio = "25+ years in software leadership and university career mentoring.",
            locationArea = "Hyderabad, Jubilee Hills", languages = setOf("English", "Hindi", "Telugu")
        )
        val pendingMentor = UserProfile(
            id = "u_mentor_karthik", name = "Karthik Subramanian", email = "karthik@example.com", phone = "9876543215",
            category = UserCategory.MENTOR, age = 49, dateOfBirth = "1977-07-04", verified = true,
            bio = "Renewable energy engineer hoping to guide young graduates.",
            locationArea = "Coimbatore, RS Puram", languages = setOf("English", "Tamil")
        )
        val admin = UserProfile(
            id = "u_admin", name = "CareConnect Moderator", email = "admin@careconnect.org", phone = "9000000000",
            category = UserCategory.ADMIN, age = 34, dateOfBirth = "1992-02-10", verified = true,
            bio = "Platform safety and moderation team.",
            locationArea = "India", languages = setOf("English")
        )

        _users.addAll(listOf(meera, arjun, sundaram, kavya, drRao, pendingMentor, admin))

        _preferences["u_meera"] = MatchPreferences(
            userId = "u_meera",
            purposes = setOf("Companionship", "Conversation", "Storytelling"),
            interests = setOf("Music", "Gardening", "Sharing Experiences", "Cooking"),
            personalityTraits = setOf("Warm", "Calm", "Listener"),
            conversationStyle = "Text & Voice",
            availability = setOf("Evenings", "Weekends"),
            ageRangeMin = 18, ageRangeMax = 85,
            languages = setOf("English", "Tamil")
        )
        _preferences["u_arjun"] = MatchPreferences(
            userId = "u_arjun",
            purposes = setOf("Companionship", "Conversation", "Guidance"),
            interests = setOf("Music", "Gardening", "Learning Life Experiences", "Sharing Experiences"),
            personalityTraits = setOf("Warm", "Reflective", "Humorous"),
            conversationStyle = "Text & Voice",
            availability = setOf("Evenings", "Weekends"),
            ageRangeMin = 18, ageRangeMax = 85,
            languages = setOf("English", "Tamil")
        )
        _preferences["u_sundaram"] = MatchPreferences(
            userId = "u_sundaram",
            purposes = setOf("Storytelling", "Hobby Sharing", "Friendship"),
            interests = setOf("Chess", "History", "Reading", "Walking"),
            personalityTraits = setOf("Calm", "Reflective"),
            conversationStyle = "Slow & thoughtful",
            availability = setOf("Mornings", "Evenings"),
            ageRangeMin = 18, ageRangeMax = 90,
            languages = setOf("English", "Hindi", "Kannada")
        )
        _preferences["u_kavya"] = MatchPreferences(
            userId = "u_kavya",
            purposes = setOf("Companionship", "Friendship", "Guidance"),
            interests = setOf("Cooking", "Reading", "Art", "Music"),
            personalityTraits = setOf("Warm", "Calm", "Listener"),
            conversationStyle = "Text",
            availability = setOf("Evenings", "Weekends"),
            ageRangeMin = 18, ageRangeMax = 85,
            languages = setOf("English", "Malayalam")
        )
        _preferences["u_mentor_rao"] = MatchPreferences(
            userId = "u_mentor_rao",
            purposes = setOf("Guidance", "Conversation"),
            interests = setOf("Technology", "Reading", "Sharing Experiences"),
            personalityTraits = setOf("Calm", "Warm"),
            conversationStyle = "Text & Voice",
            availability = setOf("Weekends"),
            ageRangeMin = 18, ageRangeMax = 65,
            languages = setOf("English", "Hindi", "Telugu")
        )
        _preferences["u_mentor_karthik"] = MatchPreferences(
            userId = "u_mentor_karthik",
            purposes = setOf("Guidance", "Hobby Sharing"),
            interests = setOf("Technology", "Walking", "Gardening"),
            personalityTraits = setOf("Reflective", "Listener"),
            conversationStyle = "Text",
            availability = setOf("Evenings"),
            ageRangeMin = 18, ageRangeMax = 65,
            languages = setOf("English", "Tamil")
        )

        _mentors.addAll(
            listOf(
                MentorProfile(
                    userId = "u_mentor_rao",
                    expertise = listOf("Career Planning", "Software Engineering", "Leadership"),
                    experience = "25 years building engineering teams and mentoring graduates.",
                    education = "Ph.D. Computer Science",
                    verificationStatus = VerificationStatus.APPROVED
                ),
                MentorProfile(
                    userId = "u_mentor_karthik",
                    expertise = listOf("Clean Energy", "Higher Studies", "Project Management"),
                    experience = "18 years in solar infrastructure projects.",
                    education = "M.Tech Electrical Engineering",
                    verificationStatus = VerificationStatus.PENDING
                )
            )
        )

        // Pre-seed one accepted connection (Meera <-> Arjun) and one pending (Kavya -> Meera)
        _connections.add(
            Connection(
                id = "c_meera_arjun", userA = "u_meera", userB = "u_arjun",
                requestedBy = "u_arjun", status = ConnectionStatus.ACCEPTED,
                requestedAt = now - 48 * hour, acceptedAt = now - 36 * hour,
                favourites = setOf("u_meera")
            )
        )
        _connections.add(
            Connection(
                id = "c_kavya_meera", userA = "u_kavya", userB = "u_meera",
                requestedBy = "u_kavya", status = ConnectionStatus.PENDING,
                requestedAt = now - 6 * hour
            )
        )

        _messages.addAll(
            listOf(
                ChatMessage(
                    id = "m1", connectionId = "c_meera_arjun", senderId = "u_arjun",
                    type = MessageType.TEXT,
                    content = "Hello Meera ji! I saw we both love music and gardening.",
                    sentAt = now - 30 * hour
                ),
                ChatMessage(
                    id = "m2", connectionId = "c_meera_arjun", senderId = "u_meera",
                    type = MessageType.TEXT,
                    content = "Welcome Arjun! My jasmine plant just bloomed this morning. Do you grow herbs?",
                    sentAt = now - 28 * hour
                )
            )
        )

        _stories.addAll(
            listOf(
                Story(
                    id = "s1", authorId = "u_meera", authorName = "Meera Iyer",
                    authorCategory = UserCategory.ELDERLY,
                    title = "Sundays on the Veranda with Radio Ceylon",
                    body = "Before playlists existed, our whole street gathered around one wooden radio every Sunday morning. We learned patience by waiting for our favourite song.",
                    theme = "Childhood", createdAt = now - 72 * hour
                ),
                Story(
                    id = "s2", authorId = "u_sundaram", authorName = "Sundaram Rao",
                    authorCategory = UserCategory.ELDERLY,
                    title = "The Bridge That Taught Me Humility",
                    body = "On my first engineering site, a senior mason spotted a drainage flaw I missed in my drawings. Good ideas never care about titles.",
                    theme = "Life Lesson", createdAt = now - 20 * hour
                ),
                Story(
                    id = "s3", authorId = "u_arjun", authorName = "Arjun Nair",
                    authorCategory = UserCategory.YOUNG,
                    title = "First Harvest from Two Clay Pots",
                    body = "My grandmother taught me how to save kitchen compost. Last week I picked fresh mint from my hostel balcony for the first time.",
                    theme = "Gratitude", createdAt = now - 5 * hour
                )
            )
        )
    }

    override fun registerUser(
        user: UserProfile,
        prefs: MatchPreferences,
        mentorProfile: MentorProfile?
    ): UserProfile {
        _users.add(user)
        _preferences[user.id] = prefs
        if (mentorProfile != null) _mentors.add(mentorProfile)
        return user
    }

    override fun updateUser(user: UserProfile) {
        val idx = _users.indexOfFirst { it.id == user.id }
        if (idx >= 0) _users[idx] = user
    }

    override fun updatePreferences(prefs: MatchPreferences) {
        _preferences[prefs.userId] = prefs
    }

    override fun deleteUser(userId: String) {
        val removedConnIds = _connections.filter { it.involves(userId) }.map { it.id }.toSet()
        _users.removeAll { it.id == userId }
        _preferences.remove(userId)
        _connections.removeAll { it.id in removedConnIds }
        _messages.removeAll { it.connectionId in removedConnIds || it.senderId == userId }
        _blocks.removeAll { it.blockerId == userId || it.blockedId == userId }
        _mentors.removeAll { it.userId == userId }
        _mentorshipRequests.removeAll { it.mentorId == userId || it.menteeId == userId }
        _stories.removeAll { it.authorId == userId }
    }

    private fun isBlocked(a: String, b: String): Boolean =
        _blocks.any { (it.blockerId == a && it.blockedId == b) || (it.blockerId == b && it.blockedId == a) }

    override fun sendConnectionRequest(fromId: String, toId: String): Result<Connection> {
        val from = _users.find { it.id == fromId } ?: return Result.failure(IllegalArgumentException("Sender not found"))
        val to = _users.find { it.id == toId } ?: return Result.failure(IllegalArgumentException("Recipient not found"))
        if (from.status != AccountStatus.ACTIVE) return Result.failure(IllegalStateException("Account suspended"))
        if (to.status != AccountStatus.ACTIVE) return Result.failure(IllegalStateException("Recipient account unavailable"))
        if (from.category == UserCategory.ADMIN || to.category == UserCategory.ADMIN) {
            return Result.failure(IllegalStateException("Admin accounts cannot connect"))
        }
        if (fromId == toId) return Result.failure(IllegalArgumentException("Cannot connect with yourself"))
        if (isBlocked(fromId, toId)) return Result.failure(IllegalStateException("Cannot connect with a blocked user"))
        val existing = _connections.find { it.involves(fromId) && it.involves(toId) && it.status in listOf(ConnectionStatus.PENDING, ConnectionStatus.ACCEPTED) }
        if (existing != null) return Result.failure(IllegalStateException("Connection already pending or active"))
        val conn = Connection(
            id = "c_${UUID.randomUUID().toString().take(8)}",
            userA = fromId, userB = toId,
            requestedBy = fromId,
            status = ConnectionStatus.PENDING,
            requestedAt = System.currentTimeMillis()
        )
        _connections.add(conn)
        return Result.success(conn)
    }

    override fun respondToConnection(connectionId: String, actorId: String, accept: Boolean): Result<Connection> {
        val actor = _users.find { it.id == actorId } ?: return Result.failure(IllegalArgumentException("User not found"))
        if (actor.status != AccountStatus.ACTIVE) return Result.failure(IllegalStateException("Account suspended"))
        val idx = _connections.indexOfFirst { it.id == connectionId }
        if (idx < 0) return Result.failure(IllegalArgumentException("Connection not found"))
        val conn = _connections[idx]
        if (!conn.involves(actorId) || conn.requestedBy == actorId) {
            return Result.failure(IllegalStateException("Only recipient can respond"))
        }
        if (conn.status != ConnectionStatus.PENDING) {
            return Result.failure(IllegalStateException("Connection is no longer pending"))
        }
        if (isBlocked(conn.userA, conn.userB)) {
            return Result.failure(IllegalStateException("Cannot respond for blocked users"))
        }
        val updated = conn.copy(
            status = if (accept) ConnectionStatus.ACCEPTED else ConnectionStatus.DECLINED,
            acceptedAt = if (accept) System.currentTimeMillis() else null
        )
        _connections[idx] = updated
        return Result.success(updated)
    }

    override fun removeConnection(connectionId: String, actorId: String): Result<Unit> {
        val idx = _connections.indexOfFirst { it.id == connectionId }
        if (idx < 0) return Result.failure(IllegalArgumentException("Connection not found"))
        val conn = _connections[idx]
        if (!conn.involves(actorId)) return Result.failure(IllegalStateException("Not part of this connection"))
        if (conn.status !in listOf(ConnectionStatus.PENDING, ConnectionStatus.ACCEPTED)) {
            return Result.failure(IllegalStateException("Connection is already closed"))
        }
        _connections[idx] = conn.copy(status = ConnectionStatus.REMOVED)
        return Result.success(Unit)
    }

    override fun toggleFavourite(connectionId: String, userId: String) {
        val idx = _connections.indexOfFirst { it.id == connectionId }
        if (idx < 0) return
        val conn = _connections[idx]
        if (!conn.involves(userId) || conn.status != ConnectionStatus.ACCEPTED) return
        val favs = if (userId in conn.favourites) conn.favourites - userId else conn.favourites + userId
        _connections[idx] = conn.copy(favourites = favs)
    }

    override fun sendMessage(connectionId: String, senderId: String, type: MessageType, content: String): Result<ChatMessage> {
        val sender = _users.find { it.id == senderId } ?: return Result.failure(IllegalArgumentException("Sender not found"))
        if (sender.status != AccountStatus.ACTIVE) return Result.failure(IllegalStateException("Account suspended"))
        val conn = _connections.find { it.id == connectionId } ?: return Result.failure(IllegalArgumentException("Connection not found"))
        if (!conn.involves(senderId)) return Result.failure(IllegalStateException("Not part of this connection"))
        if (conn.status != ConnectionStatus.ACCEPTED) return Result.failure(IllegalStateException("Messaging unlocks only after mutual acceptance"))
        if (isBlocked(conn.userA, conn.userB)) return Result.failure(IllegalStateException("Messaging unavailable for blocked users"))
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))

        val warning = if (type == MessageType.TEXT) ScamDetector.analyze(trimmed) else null
        val msg = ChatMessage(
            id = "m_${UUID.randomUUID().toString().take(8)}",
            connectionId = connectionId,
            senderId = senderId,
            type = type,
            content = trimmed,
            sentAt = System.currentTimeMillis(),
            scamWarning = warning
        )
        _messages.add(msg)
        return Result.success(msg)
    }

    override fun sendMentorshipRequest(mentorId: String, menteeId: String, goal: String): Result<MentorshipRequest> {
        val mentor = _mentors.find { it.userId == mentorId && it.verificationStatus == VerificationStatus.APPROVED }
            ?: return Result.failure(IllegalStateException("Mentor not verified"))
        val mentorUser = _users.find { it.id == mentorId } ?: return Result.failure(IllegalArgumentException("Mentor not found"))
        val mentee = _users.find { it.id == menteeId } ?: return Result.failure(IllegalArgumentException("Mentee not found"))
        if (mentorUser.status != AccountStatus.ACTIVE || mentee.status != AccountStatus.ACTIVE) {
            return Result.failure(IllegalStateException("Account suspended"))
        }
        if (mentee.category != UserCategory.YOUNG) return Result.failure(IllegalStateException("Only Young users can request mentorship"))
        if (isBlocked(mentorId, menteeId)) return Result.failure(IllegalStateException("Cannot send request to blocked user"))
        val duplicate = _mentorshipRequests.any {
            it.mentorId == mentorId && it.menteeId == menteeId &&
                it.status in listOf(RequestStatus.PENDING, RequestStatus.ACCEPTED)
        }
        if (duplicate) return Result.failure(IllegalStateException("Mentorship request already active or pending"))
        if (goal.isBlank()) return Result.failure(IllegalArgumentException("Please enter a short mentorship goal"))

        val req = MentorshipRequest(
            id = "mr_${UUID.randomUUID().toString().take(8)}",
            mentorId = mentor.userId,
            menteeId = menteeId,
            goal = goal.trim(),
            status = RequestStatus.PENDING,
            createdAt = System.currentTimeMillis()
        )
        _mentorshipRequests.add(req)
        return Result.success(req)
    }

    override fun respondToMentorshipRequest(requestId: String, mentorId: String, accept: Boolean): Result<MentorshipRequest> {
        val mentorUser = _users.find { it.id == mentorId } ?: return Result.failure(IllegalArgumentException("Mentor not found"))
        if (mentorUser.status != AccountStatus.ACTIVE) return Result.failure(IllegalStateException("Account suspended"))
        val idx = _mentorshipRequests.indexOfFirst { it.id == requestId }
        if (idx < 0) return Result.failure(IllegalArgumentException("Request not found"))
        val req = _mentorshipRequests[idx]
        if (req.mentorId != mentorId) return Result.failure(IllegalStateException("Only the mentor can respond"))
        if (req.status != RequestStatus.PENDING) return Result.failure(IllegalStateException("Request is no longer pending"))
        if (isBlocked(req.mentorId, req.menteeId)) return Result.failure(IllegalStateException("Cannot respond for blocked users"))
        val updated = req.copy(status = if (accept) RequestStatus.ACCEPTED else RequestStatus.DECLINED)
        _mentorshipRequests[idx] = updated
        return Result.success(updated)
    }

    override fun addStory(story: Story): Story {
        _stories.add(0, story)
        return story
    }

    override fun blockUser(blockerId: String, blockedId: String) {
        if (blockerId == blockedId) return
        if (_blocks.none { it.blockerId == blockerId && it.blockedId == blockedId }) {
            _blocks.add(BlockRecord(blockerId, blockedId, System.currentTimeMillis()))
        }
        // End active messaging on block
        _connections.replaceAll {
            if (it.involves(blockerId) && it.involves(blockedId) && it.status in listOf(ConnectionStatus.PENDING, ConnectionStatus.ACCEPTED)) {
                it.copy(status = ConnectionStatus.REMOVED)
            } else it
        }
    }

    override fun unblockUser(blockerId: String, blockedId: String) {
        _blocks.removeAll { it.blockerId == blockerId && it.blockedId == blockedId }
    }

    override fun submitReport(
        reporterId: String,
        targetType: ReportTargetType,
        targetId: String,
        reason: String
    ): Report {
        val report = Report(
            id = "r_${UUID.randomUUID().toString().take(8)}",
            reporterId = reporterId,
            targetType = targetType,
            targetId = targetId,
            reason = reason,
            createdAt = System.currentTimeMillis()
        )
        _reports.add(0, report)
        return report
    }

    private fun requireAdmin(adminId: String): Result<UserProfile> {
        val admin = _users.find { it.id == adminId && it.category == UserCategory.ADMIN }
        return if (admin != null) Result.success(admin)
        else Result.failure(SecurityException("Admin role required"))
    }

    override fun setAccountStatus(adminId: String, targetUserId: String, status: AccountStatus): Result<Unit> =
        requireAdmin(adminId).mapCatching {
            val idx = _users.indexOfFirst { it.id == targetUserId }
            if (idx < 0) throw IllegalArgumentException("User not found")
            _users[idx] = _users[idx].copy(status = status)
        }

    override fun setMentorVerification(adminId: String, mentorId: String, status: VerificationStatus): Result<Unit> =
        requireAdmin(adminId).mapCatching {
            val idx = _mentors.indexOfFirst { it.userId == mentorId }
            if (idx < 0) throw IllegalArgumentException("Mentor not found")
            _mentors[idx] = _mentors[idx].copy(verificationStatus = status)
        }

    override fun setStoryStatus(adminId: String, storyId: String, status: StoryStatus): Result<Unit> =
        requireAdmin(adminId).mapCatching {
            val idx = _stories.indexOfFirst { it.id == storyId }
            if (idx < 0) throw IllegalArgumentException("Story not found")
            _stories[idx] = _stories[idx].copy(status = status)
        }

    override fun resolveReport(adminId: String, reportId: String, actionTaken: String): Result<Unit> =
        requireAdmin(adminId).mapCatching {
            val idx = _reports.indexOfFirst { it.id == reportId }
            if (idx < 0) throw IllegalArgumentException("Report not found")
            _reports[idx] = _reports[idx].copy(
                status = ReportStatus.RESOLVED,
                actionTaken = actionTaken,
                reviewedBy = adminId
            )
        }
}
