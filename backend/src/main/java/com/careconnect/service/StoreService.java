package com.careconnect.service;

import com.careconnect.model.Models.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class StoreService {
    private final RestClient pythonClient;
    private final List<User> users = new CopyOnWriteArrayList<>();
    private final Map<String, String> passwordHashes = new HashMap<>(); // userId -> salted SHA-256 (shortcut: swap to BCrypt + JWT with Spring Security in prod)
    private final Map<String, Preferences> prefs = new HashMap<>();
    private final List<Connection> connections = new CopyOnWriteArrayList<>();
    private final List<Message> messages = new CopyOnWriteArrayList<>();
    private final List<MentorProfile> mentors = new CopyOnWriteArrayList<>();
    private final List<Story> stories = new CopyOnWriteArrayList<>();
    private final List<Report> reports = new CopyOnWriteArrayList<>();
    private final List<Block> blocks = new CopyOnWriteArrayList<>();

    public StoreService(@Value("${careconnect.python.url}") String pythonUrl) {
        this.pythonClient = RestClient.builder().baseUrl(pythonUrl).build();
        seed();
    }

    private void seed() {
        long now = System.currentTimeMillis();
        long hr = 3_600_000L;

        users.addAll(List.of(
            new User("u_meera", "Meera Iyer", "meera@example.com", "ELDERLY", 64, "Chennai, Adyar",
                "Retired music teacher who loves terrace gardening and warm evening chats.", true, "ACTIVE"),
            new User("u_arjun", "Arjun Nair", "arjun@example.com", "YOUNG", 21, "Chennai, Velachery",
                "Final-year student learning guitar, urban gardening, and life perspective.", true, "ACTIVE"),
            new User("u_sundaram", "Sundaram Rao", "sundaram@example.com", "ELDERLY", 71, "Bengaluru, Jayanagar",
                "Former civil engineer, chess enthusiast, and storyteller.", true, "ACTIVE"),
            new User("u_kavya", "Kavya Menon", "kavya@example.com", "YOUNG", 24, "Kochi, Panampilly",
                "Designer seeking calm conversations, books, and cooking tips.", true, "ACTIVE"),
            new User("u_mentor_rao", "Dr. Ananya Rao", "ananya.rao@example.com", "MENTOR", 56, "Hyderabad, Jubilee Hills",
                "25+ years in software leadership and university career mentoring.", true, "ACTIVE"),
            new User("u_admin", "CareConnect Moderator", "admin@careconnect.org", "ADMIN", 34, "India",
                "Platform safety and moderation team.", true, "ACTIVE")
        ));
        for (User u : users) {
            passwordHashes.put(u.id(), hashPassword(u.id(), "demo123"));
        }

        prefs.put("u_meera", new Preferences("u_meera",
            List.of("Music", "Gardening", "Cooking", "Sharing Experiences"),
            List.of("Companionship", "Conversation", "Storytelling"),
            List.of("Warm", "Calm"), "Text & Voice",
            List.of("Evenings", "Weekends"), List.of("English", "Tamil")));
        prefs.put("u_arjun", new Preferences("u_arjun",
            List.of("Music", "Gardening", "Sharing Experiences"),
            List.of("Companionship", "Conversation", "Guidance"),
            List.of("Warm", "Reflective"), "Text & Voice",
            List.of("Evenings", "Weekends"), List.of("English", "Tamil")));
        prefs.put("u_sundaram", new Preferences("u_sundaram",
            List.of("Chess", "History", "Reading"),
            List.of("Storytelling", "Friendship"),
            List.of("Calm", "Reflective"), "Slow & thoughtful",
            List.of("Mornings", "Evenings"), List.of("English", "Hindi")));
        prefs.put("u_kavya", new Preferences("u_kavya",
            List.of("Cooking", "Reading", "Music"),
            List.of("Companionship", "Friendship"),
            List.of("Warm", "Calm"), "Text",
            List.of("Evenings", "Weekends"), List.of("English", "Malayalam")));
        prefs.put("u_mentor_rao", new Preferences("u_mentor_rao",
            List.of("Technology", "Reading", "Sharing Experiences"),
            List.of("Guidance", "Conversation"),
            List.of("Calm", "Warm"), "Text & Voice",
            List.of("Weekends"), List.of("English", "Hindi")));

        mentors.add(new MentorProfile(
            "u_mentor_rao", "Dr. Ananya Rao",
            List.of("Career Planning", "Software Engineering", "Leadership"),
            "Ph.D. Computer Science",
            "25 years building engineering teams and mentoring graduates.",
            "APPROVED"
        ));

        connections.add(new Connection("c_meera_arjun", "u_meera", "u_arjun", "u_arjun",
            "ACCEPTED", now - 48 * hr, new HashSet<>(Set.of("u_meera"))));
        connections.add(new Connection("c_kavya_meera", "u_kavya", "u_meera", "u_kavya",
            "PENDING", now - 6 * hr, new HashSet<>()));

        messages.add(new Message("m1", "c_meera_arjun", "u_arjun", "TEXT",
            "Hello Meera ji! I saw we both love music and gardening.", now - 30 * hr, false, null));
        messages.add(new Message("m2", "c_meera_arjun", "u_meera", "TEXT",
            "Welcome Arjun! My jasmine plant just bloomed this morning.", now - 28 * hr, false, null));

        stories.add(new Story("s1", "u_meera", "Meera Iyer", "ELDERLY", "Childhood",
            "Sundays on the Veranda with Radio Ceylon",
            "Our whole street gathered around one wooden radio every Sunday morning.", "PUBLISHED", now - 72 * hr));
        stories.add(new Story("s2", "u_sundaram", "Sundaram Rao", "ELDERLY", "Life Lesson",
            "The Bridge That Taught Me Humility",
            "A senior mason spotted a drainage flaw I missed. Good ideas never care about titles.", "PUBLISHED", now - 20 * hr));
    }

    public boolean pythonHealthy() {
        try {
            Map<?, ?> res = pythonClient.get().uri("/health").retrieve().body(Map.class);
            return res != null && "ok".equals(res.get("status"));
        } catch (Exception e) {
            return false;
        }
    }

    private String hashPassword(String salt, String raw) {
        try {
            var md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((salt + ":" + raw).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (Exception e) {
            throw new IllegalStateException("Hashing unavailable", e);
        }
    }

    public User login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Email and password are required");
        }
        User u = users.stream()
            .filter(x -> x.email().equalsIgnoreCase(email.trim()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if ("SUSPENDED".equals(u.status())) {
            throw new IllegalStateException("This account is suspended. Contact moderation.");
        }
        String expected = passwordHashes.get(u.id());
        if (expected == null || !expected.equals(hashPassword(u.id(), password))) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return u;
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
        if (users.stream().anyMatch(x -> x.email().equalsIgnoreCase(cleanEmail))) {
            throw new IllegalStateException("An account with this email already exists");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        int age;
        try {
            var dob = java.time.LocalDate.parse(isoDob.trim());
            age = java.time.Period.between(dob, java.time.LocalDate.now()).getYears();
        } catch (Exception e) {
            throw new IllegalArgumentException("Enter a valid date of birth (YYYY-MM-DD)");
        }
        if (age < 18) {
            throw new IllegalArgumentException("CareConnect direct connections require users to be 18+");
        }
        String role = Set.of("ELDERLY", "YOUNG", "MENTOR").contains(category) ? category : "YOUNG";
        String id = "u_" + UUID.randomUUID().toString().substring(0, 8);
        User created = new User(
            id, name.trim(), cleanEmail, role, age,
            (area == null || area.isBlank()) ? "India" : area.trim(),
            (bio == null || bio.isBlank()) ? "Looking forward to meaningful intergenerational conversations." : bio.trim(),
            true, "ACTIVE"
        );
        users.add(created);
        passwordHashes.put(id, hashPassword(id, password));
        List<String> chosenInterests = (interests == null || interests.isEmpty())
            ? List.of("Music", "Reading") : interests;
        prefs.put(id, new Preferences(
            id, chosenInterests, List.of("Companionship", "Conversation"),
            List.of("Warm", "Calm"), "Text & Voice",
            List.of("Evenings", "Weekends"), List.of("English")
        ));
        if ("MENTOR".equals(role)) {
            mentors.add(new MentorProfile(id, created.name(), List.of("Life Guidance"),
                "Pending verification", created.bio(), "PENDING"));
        }
        return created;
    }

    public List<User> getUsers() { return users; }
    public Optional<User> findUser(String id) { return users.stream().filter(u -> u.id().equals(id)).findFirst(); }
    public List<MentorProfile> getMentors() { return mentors; }
    public List<Story> getStories() { return stories; }
    public List<Report> getReports() { return reports; }

    public boolean isBlocked(String a, String b) {
        return blocks.stream().anyMatch(x ->
            (x.blockerId().equals(a) && x.blockedId().equals(b)) ||
            (x.blockerId().equals(b) && x.blockedId().equals(a)));
    }

    @SuppressWarnings("unchecked")
    public List<MatchResult> getMatches(String meId, boolean friendMode) {
        User me = findUser(meId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Preferences myP = prefs.getOrDefault(meId, new Preferences(meId, List.of(), List.of(), List.of(), "Text & Voice", List.of(), List.of("English")));

        List<MatchResult> results = new ArrayList<>();
        for (User candidate : users) {
            if (candidate.id().equals(meId) || "ADMIN".equals(candidate.category())
                || !"ACTIVE".equals(candidate.status()) || !candidate.verified()
                || isBlocked(meId, candidate.id())) continue;

            Preferences cp = prefs.getOrDefault(candidate.id(), myP);
            Map<String, Object> payload = Map.of(
                "me", Map.of(
                    "age", me.age(), "interests", myP.interests(), "purposes", myP.purposes(),
                    "traits", myP.traits(), "style", myP.style(), "availability", myP.availability(), "languages", myP.languages()
                ),
                "candidate", Map.of(
                    "age", candidate.age(), "interests", cp.interests(), "purposes", cp.purposes(),
                    "traits", cp.traits(), "style", cp.style(), "availability", cp.availability(), "languages", cp.languages()
                ),
                "friend_mode", friendMode
            );

            try {
                Map<String, Object> res = pythonClient.post().uri("/score").body(payload).retrieve().body(Map.class);
                double score = ((Number) res.get("score")).doubleValue();
                int percent = ((Number) res.get("percent")).intValue();
                List<String> shared = (List<String>) res.get("shared_interests");
                List<String> reasons = (List<String>) res.get("reasons");
                results.add(new MatchResult(candidate, score, percent, shared, reasons, "python-fastapi"));
            } catch (Exception e) {
                // shortcut: fallback if Python service is stopped during quick dev; enforce required in prod.
                results.add(new MatchResult(candidate, 0.5, 50, List.of(),
                    List.of("Fallback match (start python-service for full scoring)."), "java-fallback"));
            }
        }
        results.sort(Comparator.comparingDouble(MatchResult::score).reversed());
        return results;
    }

    public List<Connection> getConnectionsFor(String userId) {
        return connections.stream().filter(c -> c.involves(userId)).toList();
    }

    public Connection sendConnectionRequest(String fromId, String toId) {
        if (fromId.equals(toId)) throw new IllegalArgumentException("Cannot connect with yourself");
        if (isBlocked(fromId, toId)) throw new IllegalStateException("Cannot connect with a blocked user");
        boolean exists = connections.stream().anyMatch(c ->
            c.involves(fromId) && c.involves(toId) && List.of("PENDING", "ACCEPTED").contains(c.status()));
        if (exists) throw new IllegalStateException("Connection already pending or active");
        Connection conn = new Connection("c_" + UUID.randomUUID().toString().substring(0, 8),
            fromId, toId, fromId, "PENDING", System.currentTimeMillis(), new HashSet<>());
        connections.add(conn);
        return conn;
    }

    public Connection respondConnection(String connId, String actorId, boolean accept) {
        for (int i = 0; i < connections.size(); i++) {
            Connection c = connections.get(i);
            if (c.id().equals(connId)) {
                if (!c.involves(actorId) || c.requestedBy().equals(actorId) || !"PENDING".equals(c.status())) {
                    throw new IllegalStateException("Cannot respond to this connection");
                }
                Connection updated = new Connection(c.id(), c.userA(), c.userB(), c.requestedBy(),
                    accept ? "ACCEPTED" : "DECLINED", c.requestedAt(), c.favourites());
                connections.set(i, updated);
                return updated;
            }
        }
        throw new IllegalArgumentException("Connection not found");
    }

    public List<Message> getMessages(String connId) {
        return messages.stream().filter(m -> m.connectionId().equals(connId))
            .sorted(Comparator.comparingLong(Message::sentAt)).toList();
    }

    @SuppressWarnings("unchecked")
    public Message sendMessage(String connId, String senderId, String type, String content) {
        Connection c = connections.stream().filter(x -> x.id().equals(connId)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));
        if (!c.involves(senderId) || !"ACCEPTED".equals(c.status())) {
            throw new IllegalStateException("Messaging unlocks only after mutual acceptance");
        }
        if (isBlocked(c.userA(), c.userB())) {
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
            } catch (Exception ignored) {
                // shortcut: skip scam check if Python service is down during local dev.
            }
        }

        Message msg = new Message("m_" + UUID.randomUUID().toString().substring(0, 8),
            connId, senderId, type, content.trim(), System.currentTimeMillis(), flagged, warning);
        messages.add(msg);
        return msg;
    }

    public Story addStory(String authorId, String theme, String title, String body) {
        User u = findUser(authorId).orElseThrow(() -> new IllegalArgumentException("Author not found"));
        Story s = new Story("s_" + UUID.randomUUID().toString().substring(0, 8),
            u.id(), u.name(), u.category(), theme, title.trim(), body.trim(), "PUBLISHED", System.currentTimeMillis());
        stories.add(0, s);
        return s;
    }

    public void blockUser(String blockerId, String blockedId) {
        if (!isBlocked(blockerId, blockedId)) {
            blocks.add(new Block(blockerId, blockedId, System.currentTimeMillis()));
        }
        for (int i = 0; i < connections.size(); i++) {
            Connection c = connections.get(i);
            if (c.involves(blockerId) && c.involves(blockedId) && List.of("PENDING", "ACCEPTED").contains(c.status())) {
                connections.set(i, new Connection(c.id(), c.userA(), c.userB(), c.requestedBy(),
                    "REMOVED", c.requestedAt(), c.favourites()));
            }
        }
    }

    public Report addReport(String reporterId, String targetType, String targetId, String reason) {
        Report r = new Report("r_" + UUID.randomUUID().toString().substring(0, 8),
            reporterId, targetType, targetId, reason, "OPEN", System.currentTimeMillis());
        reports.add(0, r);
        return r;
    }

    public User toggleSuspend(String targetId) {
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.id().equals(targetId)) {
                String next = "ACTIVE".equals(u.status()) ? "SUSPENDED" : "ACTIVE";
                User updated = new User(u.id(), u.name(), u.email(), u.category(), u.age(),
                    u.area(), u.bio(), u.verified(), next);
                users.set(i, updated);
                return updated;
            }
        }
        throw new IllegalArgumentException("User not found");
    }
}
