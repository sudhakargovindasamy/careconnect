package com.careconnect.model;

import java.util.List;
import java.util.Set;

public class Models {
    public record User(
        String id, String name, String email, String category,
        int age, String area, String bio, boolean verified, String status
    ) {}

    public record Preferences(
        String userId, List<String> interests, List<String> purposes,
        List<String> traits, String style, List<String> availability, List<String> languages
    ) {}

    public record MatchResult(
        User user, double score, int percent,
        List<String> sharedInterests, List<String> reasons, String scoredBy
    ) {}

    public record Connection(
        String id, String userA, String userB, String requestedBy,
        String status, long requestedAt, Set<String> favourites
    ) {
        public boolean involves(String uid) {
            return userA.equals(uid) || userB.equals(uid);
        }
    }

    public record Message(
        String id, String connectionId, String senderId, String type,
        String content, long sentAt, boolean flagged, String scamWarning
    ) {}

    public record MentorProfile(
        String userId, String name, List<String> expertise,
        String education, String experience, String status
    ) {}

    public record Story(
        String id, String authorId, String authorName, String authorCategory,
        String theme, String title, String body, String status, long createdAt
    ) {}

    public record Report(
        String id, String reporterId, String targetType, String targetId,
        String reason, String status, long createdAt
    ) {}

    public record Block(String blockerId, String blockedId, long createdAt) {}

    public record ProfileDetails(
        User user, List<String> interests, List<String> purposes,
        List<String> traits, String style, List<String> availability, List<String> languages
    ) {}
}
