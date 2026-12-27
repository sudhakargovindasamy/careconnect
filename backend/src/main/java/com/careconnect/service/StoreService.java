package com.careconnect.service;

import com.careconnect.entity.Entities.*;
import com.careconnect.model.Models.*;
import com.careconnect.repository.Repositories.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.Period;
import java.util.*;

@Service
public class StoreService {
    private final RestClient pythonClient;
    private final UserRepo userRepo;
    private final ConnectionRepo connRepo;
    private final MessageRepo msgRepo;
    private final MentorRepo mentorRepo;
    private final StoryRepo storyRepo;
    private final ReportRepo reportRepo;
    private final BlockRepo blockRepo;

    public StoreService(
        @Value("${careconnect.python.url}") String pythonUrl,
        UserRepo userRepo, ConnectionRepo connRepo, MessageRepo msgRepo,
        MentorRepo mentorRepo, StoryRepo storyRepo, ReportRepo reportRepo, BlockRepo blockRepo
    ) {
        var httpClient = java.net.http.HttpClient.newBuilder()
            .version(java.net.http.HttpClient.Version.HTTP_1_1)
            .build();
        this.pythonClient = RestClient.builder()
            .baseUrl(pythonUrl)
            .requestFactory(new org.springframework.http.client.JdkClientHttpRequestFactory(httpClient))
            .build();
        this.userRepo = userRepo;
        this.connRepo = connRepo;
        this.msgRepo = msgRepo;
        this.mentorRepo = mentorRepo;
        this.storyRepo = storyRepo;
        this.reportRepo = reportRepo;
        this.blockRepo = blockRepo;
    }

    @PostConstruct
    public void seedIfEmpty() {
        ensureTestUser();
        if (userRepo.count() > 1) return;

        long now = System.currentTimeMillis();
        long hr = 3_600_000L;

        saveSeedUser("u_meera", "Meera Iyer", "meera@example.com", "ELDERLY", 64, "Chennai, Adyar",
            "Retired music teacher who loves terrace gardening and warm evening chats.",
            "Music,Gardening,Cooking,Sharing Experiences", "Companionship,Conversation,Storytelling",
            "Warm,Calm", "Text & Voice", "Evenings,Weekends", "English,Tamil");
        saveSeedUser("u_arjun", "Arjun Nair", "arjun@example.com", "YOUNG", 21, "Chennai, Velachery",
            "Final-year student learning guitar, urban gardening, and life perspective.",
            "Music,Gardening,Sharing Experiences", "Companionship,Conversation,Guidance",
            "Warm,Reflective", "Text & Voice", "Evenings,Weekends", "English,Tamil");
        saveSeedUser("u_sundaram", "Sundaram Rao", "sundaram@example.com", "ELDERLY", 71, "Bengaluru, Jayanagar",
            "Former civil engineer, chess enthusiast, and storyteller.",
            "Chess,History,Reading", "Storytelling,Friendship",
            "Calm,Reflective", "Slow & thoughtful", "Mornings,Evenings", "English,Hindi");
        saveSeedUser("u_kavya", "Kavya Menon", "kavya@example.com", "YOUNG", 24, "Kochi, Panampilly",
            "Designer seeking calm conversations, books, and cooking tips.",
            "Cooking,Reading,Music", "Companionship,Friendship",
            "Warm,Calm", "Text", "Evenings,Weekends", "English,Malayalam");
        saveSeedUser("u_mentor_rao", "Dr. Ananya Rao", "ananya.rao@example.com", "MENTOR", 56, "Hyderabad, Jubilee Hills",
            "25+ years in software leadership and university career mentoring.",
            "Technology,Reading,Sharing Experiences", "Guidance,Conversation",
            "Calm,Warm", "Text & Voice", "Weekends", "English,Hindi");
        saveSeedUser("u_admin", "CareConnect Moderator", "admin@careconnect.org", "ADMIN", 34, "India",
            "Platform safety and moderation team.",
            "", "", "", "Text & Voice", "", "English");

        MentorEntity mentor = new MentorEntity();
        mentor.userId = "u_mentor_rao";
        mentor.name = "Dr. Ananya Rao";
        mentor.expertise = "Career Planning,Software Engineering,Leadership";
        mentor.education = "Ph.D. Computer Science";
        mentor.experience = "25 years building engineering teams and mentoring graduates.";
        mentor.status = "APPROVED";
        mentorRepo.save(mentor);

        ConnectionEntity c1 = new ConnectionEntity();
        c1.id = "c_meera_arjun"; c1.userA = "u_meera"; c1.userB = "u_arjun";
        c1.requestedBy = "u_arjun"; c1.status = "ACCEPTED"; c1.requestedAt = now - 48 * hr; c1.favourites = "u_meera";
        connRepo.save(c1);

        ConnectionEntity c2 = new ConnectionEntity();
        c2.id = "c_kavya_meera"; c2.userA = "u_kavya"; c2.userB = "u_meera";
        c2.requestedBy = "u_kavya"; c2.status = "PENDING"; c2.requestedAt = now - 6 * hr; c2.favourites = "";
        connRepo.save(c2);

        saveSeedMsg("m1", "c_meera_arjun", "u_arjun", "Hello Meera ji! I saw we both love music and gardening.", now - 30 * hr);
        saveSeedMsg("m2", "c_meera_arjun", "u_meera", "Welcome Arjun! My jasmine plant just bloomed this morning.", now - 28 * hr);

        saveSeedStory("s1", "u_meera", "Meera Iyer", "ELDERLY", "Childhood",
            "Sundays on the Veranda with Radio Ceylon",
            "Our whole street gathered around one wooden radio every Sunday morning.", now - 72 * hr);
        saveSeedStory("s2", "u_sundaram", "Sundaram Rao", "ELDERLY", "Life Lesson",
            "The Bridge That Taught Me Humility",
            "A senior mason spotted a drainage flaw I missed. Good ideas never care about titles.", now - 20 * hr);
    }

    private void ensureTestUser() {
        if (userRepo.findByEmailIgnoreCase("testing@gmail.com").isPresent()) return;
        UserEntity u = new UserEntity();
        u.id = "u_testing";
        u.name = "Testing User";
        u.email = "testing@gmail.com";
        u.passwordHash = hashPassword(u.id, "Password@123");
        u.category = "YOUNG";
        u.age = 25;
        u.area = "Chennai";
        u.bio = "Test account for CareConnect.";
        u.verified = true;
        u.status = "ACTIVE";
        u.interests = "Music,Gardening,Reading";
        u.purposes = "Companionship,Conversation";
        u.traits = "Warm,Calm";
        u.style = "Text & Voice";
        u.availability = "Evenings,Weekends";
        u.languages = "English";
        userRepo.save(u);
    }

    private void saveSeedUser(
        String id, String name, String email, String category, int age, String area, String bio,
        String interests, String purposes, String traits, String style, String availability, String languages
    ) {
        UserEntity u = new UserEntity();
        u.id = id; u.name = name; u.email = email;
        u.passwordHash = hashPassword(id, "demo123");
        u.category = category; u.age = age; u.area = area; u.bio = bio;
        u.verified = true; u.status = "ACTIVE";
        u.interests = interests; u.purposes = purposes; u.traits = traits;
        u.style = style; u.availability = availability; u.languages = languages;
        userRepo.save(u);
    }

    private void saveSeedMsg(String id, String connId, String senderId, String content, long sentAt) {
        MessageEntity m = new MessageEntity();
        m.id = id; m.connectionId = connId; m.senderId = senderId; m.type = "TEXT";
        m.content = content; m.sentAt = sentAt; m.flagged = false;
        msgRepo.save(m);
    }

    private void saveSeedStory(String id, String authorId, String name, String cat, String theme, String title, String body, long ts) {
        StoryEntity s = new StoryEntity();
        s.id = id; s.authorId = authorId; s.authorName = name; s.authorCategory = cat;
        s.theme = theme; s.title = title; s.body = body; s.status = "PUBLISHED"; s.createdAt = ts;
        storyRepo.save(s);
    }

    private static List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) return List.of();
        return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private static User toUser(UserEntity e) {
        return new User(e.id, e.name, e.email, e.category, e.age, e.area, e.bio, e.verified, e.status);
    }

    private static Connection toConnection(ConnectionEntity e) {
        return new Connection(e.id, e.userA, e.userB, e.requestedBy, e.status, e.requestedAt, new HashSet<>(splitCsv(e.favourites)));
    }

    private static Message toMessage(MessageEntity e) {
        return new Message(e.id, e.connectionId, e.senderId, e.type, e.content, e.sentAt, e.flagged, e.scamWarning);
    }

    private static MentorProfile toMentor(MentorEntity e) {
        return new MentorProfile(e.userId, e.name, splitCsv(e.expertise), e.education, e.experience, e.status);
    }

    private static Story toStory(StoryEntity e) {
        return new Story(e.id, e.authorId, e.authorName, e.authorCategory, e.theme, e.title, e.body, e.status, e.createdAt);
    }

    private static Report toReport(ReportEntity e) {
        return new Report(e.id, e.reporterId, e.targetType, e.targetId, e.reason, e.status, e.createdAt);
    }

    private String hashPassword(String salt, String raw) {
        try {
            var md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((salt + ":" + raw).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (Exception e) {
            throw new IllegalStateException("Hashing unavailable", e);
        }
    }

    public User login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Email and password are required");
        }
        UserEntity u = userRepo.findByEmailIgnoreCase(email.trim())
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if ("SUSPENDED".equals(u.status)) {
            throw new IllegalStateException("This account is suspended. Contact moderation.");
        }
        if (!u.passwordHash.equals(hashPassword(u.id, password))) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return toUser(u);
    }

    public User signup(
        String name, String email, String password, String isoDob,
        String category, String area, String bio, List<String> interests
    ) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Full name is required");
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".") || cleanEmail.contains(" ")) {
            throw new IllegalArgumentException("Enter a valid email address");
        }
        if (userRepo.findByEmailIgnoreCase(cleanEmail).isPresent()) {
            throw new IllegalStateException("An account with this email already exists");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        int age;
        try {
            age = Period.between(LocalDate.parse(isoDob.trim()), LocalDate.now()).getYears();
        } catch (Exception e) {
            throw new IllegalArgumentException("Enter a valid date of birth (YYYY-MM-DD)");
        }
        if (age < 18) {
            throw new IllegalArgumentException("CareConnect direct connections require users to be 18+");
        }
        String role = Set.of("ELDERLY", "YOUNG", "MENTOR").contains(category) ? category : "YOUNG";
        String id = "u_" + UUID.randomUUID().toString().substring(0, 8);
        UserEntity u = new UserEntity();
        u.id = id;
        u.name = name.trim();
        u.email = cleanEmail;
        u.passwordHash = hashPassword(id, password);
        u.category = role;
        u.age = age;
        u.area = (area == null || area.isBlank()) ? "India" : area.trim();
        u.bio = (bio == null || bio.isBlank()) ? "Looking forward to meaningful intergenerational conversations." : bio.trim();
        u.verified = true;
        u.status = "ACTIVE";
        u.interests = (interests == null || interests.isEmpty()) ? "Music,Reading" : String.join(",", interests);
        u.purposes = "Companionship,Conversation";
        u.traits = "Warm,Calm";
        u.style = "Text & Voice";
        u.availability = "Evenings,Weekends";
        u.languages = "English";
        userRepo.save(u);

        if ("MENTOR".equals(role)) {
            MentorEntity m = new MentorEntity();
            m.userId = id; m.name = u.name; m.expertise = "Life Guidance";
            m.education = "Pending verification"; m.experience = u.bio; m.status = "PENDING";
            mentorRepo.save(m);
        }
        return toUser(u);
    }

    public boolean pythonHealthy() {
        try {
            Map<?, ?> res = pythonClient.get().uri("/health").retrieve().body(Map.class);
            return res != null && "ok".equals(res.get("status"));
        } catch (Exception e) {
            return false;
        }
    }

    public List<User> getUsers() {
        return userRepo.findAll().stream().map(StoreService::toUser).toList();
    }

    public ProfileDetails getProfile(String userId) {
        UserEntity u = userRepo.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return new ProfileDetails(
            toUser(u), splitCsv(u.interests), splitCsv(u.purposes),
            splitCsv(u.traits), u.style, splitCsv(u.availability), splitCsv(u.languages)
        );
    }

    public ProfileDetails updateProfile(
        String userId, String name, Integer age, String area, String bio,
        List<String> interests, List<String> purposes, List<String> traits,
        String style, List<String> availability, List<String> languages
    ) {
        UserEntity u = userRepo.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (name != null && !name.isBlank()) u.name = name.trim();
        if (age != null) {
            if (age < 18 || age > 120) throw new IllegalArgumentException("Age must be between 18 and 120");
            u.age = age;
        }
        if (area != null) u.area = area.trim().isEmpty() ? "India" : area.trim();
        if (bio != null) u.bio = bio.trim();
        if (interests != null) u.interests = String.join(",", interests);
        if (purposes != null) u.purposes = String.join(",", purposes);
        if (traits != null) u.traits = String.join(",", traits);
        if (style != null && !style.isBlank()) u.style = style.trim();
        if (availability != null) u.availability = String.join(",", availability);
        if (languages != null && !languages.isEmpty()) u.languages = String.join(",", languages);
        userRepo.save(u);
        return getProfile(userId);
    }

    public void changePassword(String userId, String currentPassword, String newPassword) {
        UserEntity u = userRepo.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (currentPassword == null || !u.passwordHash.equals(hashPassword(u.id, currentPassword))) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters");
        }
        u.passwordHash = hashPassword(u.id, newPassword);
        userRepo.save(u);
    }

    public List<MentorProfile> getMentors() {
        return mentorRepo.findAll().stream().map(StoreService::toMentor).toList();
    }

    public List<Story> getStories() {
        return storyRepo.findAllByOrderByCreatedAtDesc().stream().map(StoreService::toStory).toList();
    }

    public List<Report> getReports() {
        return reportRepo.findAllByOrderByCreatedAtDesc().stream().map(StoreService::toReport).toList();
    }

    public boolean isBlocked(String a, String b) {
        return blockRepo.existsById(a + "_" + b) || blockRepo.existsById(b + "_" + a);
    }

    @SuppressWarnings("unchecked")
    public List<MatchResult> getMatches(String meId, boolean friendMode) {
        UserEntity me = userRepo.findById(meId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<MatchResult> results = new ArrayList<>();

        for (UserEntity candidate : userRepo.findAll()) {
            if (candidate.id.equals(meId) || "ADMIN".equals(candidate.category)
                || !"ACTIVE".equals(candidate.status) || !candidate.verified
                || isBlocked(meId, candidate.id)) continue;

            Map<String, Object> payload = Map.of(
                "me", Map.of(
                    "age", me.age, "interests", splitCsv(me.interests), "purposes", splitCsv(me.purposes),
                    "traits", splitCsv(me.traits), "style", me.style, "availability", splitCsv(me.availability),
                    "languages", splitCsv(me.languages)
                ),
                "candidate", Map.of(
                    "age", candidate.age, "interests", splitCsv(candidate.interests), "purposes", splitCsv(candidate.purposes),
                    "traits", splitCsv(candidate.traits), "style", candidate.style, "availability", splitCsv(candidate.availability),
                    "languages", splitCsv(candidate.languages)
                ),
                "friend_mode", friendMode
            );

            try {
                Map<String, Object> res = pythonClient.post().uri("/score").body(payload).retrieve().body(Map.class);
                double score = ((Number) res.get("score")).doubleValue();
                int percent = ((Number) res.get("percent")).intValue();
                List<String> shared = (List<String>) res.get("shared_interests");
                List<String> reasons = (List<String>) res.get("reasons");
                results.add(new MatchResult(toUser(candidate), score, percent, shared, reasons, "python-fastapi"));
            } catch (Exception e) {
                results.add(new MatchResult(toUser(candidate), 0.5, 50, List.of(),
                    List.of("Fallback match (start python-service for full scoring)."), "java-fallback"));
            }
        }
        results.sort(Comparator.comparingDouble(MatchResult::score).reversed());
        return results;
    }

    public List<Connection> getConnectionsFor(String userId) {
        return connRepo.findByUserAOrUserB(userId, userId).stream().map(StoreService::toConnection).toList();
    }

    public Connection sendConnectionRequest(String fromId, String toId) {
        if (fromId.equals(toId)) throw new IllegalArgumentException("Cannot connect with yourself");
        if (isBlocked(fromId, toId)) throw new IllegalStateException("Cannot connect with a blocked user");
        boolean exists = connRepo.findByUserAOrUserB(fromId, fromId).stream().anyMatch(c ->
            (c.userA.equals(toId) || c.userB.equals(toId)) && List.of("PENDING", "ACCEPTED").contains(c.status));
        if (exists) throw new IllegalStateException("Connection already pending or active");

        ConnectionEntity c = new ConnectionEntity();
        c.id = "c_" + UUID.randomUUID().toString().substring(0, 8);
        c.userA = fromId; c.userB = toId; c.requestedBy = fromId;
        c.status = "PENDING"; c.requestedAt = System.currentTimeMillis(); c.favourites = "";
        return toConnection(connRepo.save(c));
    }

    public Connection respondConnection(String connId, String actorId, boolean accept) {
        ConnectionEntity c = connRepo.findById(connId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));
        boolean involves = c.userA.equals(actorId) || c.userB.equals(actorId);
        if (!involves || c.requestedBy.equals(actorId) || !"PENDING".equals(c.status)) {
            throw new IllegalStateException("Cannot respond to this connection");
        }
        c.status = accept ? "ACCEPTED" : "DECLINED";
        return toConnection(connRepo.save(c));
    }

    public List<Message> getMessages(String connId) {
        return msgRepo.findByConnectionIdOrderBySentAtAsc(connId).stream().map(StoreService::toMessage).toList();
    }

    @SuppressWarnings("unchecked")
    public Message sendMessage(String connId, String senderId, String type, String content) {
        ConnectionEntity c = connRepo.findById(connId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));
        boolean involves = c.userA.equals(senderId) || c.userB.equals(senderId);
        if (!involves || !"ACCEPTED".equals(c.status)) {
            throw new IllegalStateException("Messaging unlocks only after mutual acceptance");
        }
        if (isBlocked(c.userA, c.userB)) {
            throw new IllegalStateException("Messaging unavailable for blocked users");
        }

        boolean flagged = false;
        String warning = null;
        if ("TEXT".equals(type)) {
            try {
                Map<String, Object> res = pythonClient.post().uri("/scam-check")
                    .body(Map.of("text", content)).retrieve().body(Map.class);
                flagged = Boolean.TRUE.equals(res.get("flagged"));
                warning = (String) res.get("warning");
            } catch (Exception ignored) {}
        }

        MessageEntity m = new MessageEntity();
        m.id = "m_" + UUID.randomUUID().toString().substring(0, 8);
        m.connectionId = connId; m.senderId = senderId; m.type = type;
        m.content = content.trim(); m.sentAt = System.currentTimeMillis();
        m.flagged = flagged; m.scamWarning = warning;
        return toMessage(msgRepo.save(m));
    }

    public Story addStory(String authorId, String theme, String title, String body) {
        UserEntity u = userRepo.findById(authorId)
            .orElseThrow(() -> new IllegalArgumentException("Author not found"));
        StoryEntity s = new StoryEntity();
        s.id = "s_" + UUID.randomUUID().toString().substring(0, 8);
        s.authorId = u.id; s.authorName = u.name; s.authorCategory = u.category;
        s.theme = theme; s.title = title.trim(); s.body = body.trim();
        s.status = "PUBLISHED"; s.createdAt = System.currentTimeMillis();
        return toStory(storyRepo.save(s));
    }

    public void blockUser(String blockerId, String blockedId) {
        String id = blockerId + "_" + blockedId;
        if (!blockRepo.existsById(id)) {
            BlockEntity b = new BlockEntity();
            b.id = id; b.blockerId = blockerId; b.blockedId = blockedId; b.createdAt = System.currentTimeMillis();
            blockRepo.save(b);
        }
        for (ConnectionEntity c : connRepo.findByUserAOrUserB(blockerId, blockerId)) {
            if ((c.userA.equals(blockedId) || c.userB.equals(blockedId)) && List.of("PENDING", "ACCEPTED").contains(c.status)) {
                c.status = "REMOVED";
                connRepo.save(c);
            }
        }
    }

    public Report addReport(String reporterId, String targetType, String targetId, String reason) {
        ReportEntity r = new ReportEntity();
        r.id = "r_" + UUID.randomUUID().toString().substring(0, 8);
        r.reporterId = reporterId; r.targetType = targetType; r.targetId = targetId;
        r.reason = reason; r.status = "OPEN"; r.createdAt = System.currentTimeMillis();
        return toReport(reportRepo.save(r));
    }

    public User toggleSuspend(String targetId) {
        UserEntity u = userRepo.findById(targetId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.status = "ACTIVE".equals(u.status) ? "SUSPENDED" : "ACTIVE";
        return toUser(userRepo.save(u));
    }
}
