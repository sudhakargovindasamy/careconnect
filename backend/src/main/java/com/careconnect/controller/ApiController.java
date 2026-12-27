package com.careconnect.controller;

import com.careconnect.model.Models.*;
import com.careconnect.service.StoreService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {
    private final StoreService store;

    public ApiController(StoreService store) {
        this.store = store;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "ok", "backend", "spring-boot", "pythonConnected", store.pythonHealthy());
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(store.login(body.get("email"), body.get("password")));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/auth/signup")
    public ResponseEntity<?> signup(@RequestBody Map<String, Object> body) {
        try {
            List<String> interests = body.get("interests") instanceof List<?> list
                ? list.stream().map(String::valueOf).toList()
                : List.of();
            return ResponseEntity.ok(store.signup(
                (String) body.get("name"),
                (String) body.get("email"),
                (String) body.get("password"),
                (String) body.get("dob"),
                String.valueOf(body.getOrDefault("category", "YOUNG")),
                (String) body.get("area"),
                (String) body.get("bio"),
                interests
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/users")
    public List<User> users() {
        return store.getUsers();
    }

    @GetMapping("/matches")
    public List<MatchResult> matches(
        @RequestParam String userId,
        @RequestParam(defaultValue = "false") boolean friendMode
    ) {
        return store.getMatches(userId, friendMode);
    }

    @GetMapping("/mentors")
    public List<MentorProfile> mentors() {
        return store.getMentors();
    }

    @GetMapping("/connections")
    public List<Connection> connections(@RequestParam String userId) {
        return store.getConnectionsFor(userId);
    }

    @PostMapping("/connections")
    public ResponseEntity<?> createConnection(@RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(store.sendConnectionRequest(body.get("fromId"), body.get("toId")));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/connections/{id}/respond")
    public ResponseEntity<?> respondConnection(@PathVariable String id, @RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(store.respondConnection(
                id, (String) body.get("actorId"), Boolean.TRUE.equals(body.get("accept"))));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/connections/{id}/messages")
    public List<Message> messages(@PathVariable String id) {
        return store.getMessages(id);
    }

    @PostMapping("/connections/{id}/messages")
    public ResponseEntity<?> sendMessage(@PathVariable String id, @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(store.sendMessage(
                id, body.get("senderId"),
                body.getOrDefault("type", "TEXT"),
                body.getOrDefault("content", "")));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/stories")
    public List<Story> stories() {
        return store.getStories();
    }

    @PostMapping("/stories")
    public Story createStory(@RequestBody Map<String, String> body) {
        return store.addStory(body.get("authorId"), body.getOrDefault("theme", "Life Lesson"),
            body.getOrDefault("title", ""), body.getOrDefault("body", ""));
    }

    @PostMapping("/blocks")
    public Map<String, String> block(@RequestBody Map<String, String> body) {
        store.blockUser(body.get("blockerId"), body.get("blockedId"));
        return Map.of("status", "blocked");
    }

    @GetMapping("/reports")
    public List<Report> reports() {
        return store.getReports();
    }

    @PostMapping("/reports")
    public Report report(@RequestBody Map<String, String> body) {
        return store.addReport(body.get("reporterId"),
            body.getOrDefault("targetType", "USER"),
            body.get("targetId"),
            body.getOrDefault("reason", "Reported by user"));
    }

    @PostMapping("/admin/users/{id}/toggle-suspend")
    public User toggleSuspend(@PathVariable String id) {
        return store.toggleSuspend(id);
    }
}
