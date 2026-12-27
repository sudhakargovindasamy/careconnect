package com.careconnect.entity;

import jakarta.persistence.*;

public class Entities {

    @Entity
    @Table(name = "users")
    public static class UserEntity {
        @Id public String id;
        @Column(nullable = false) public String name;
        @Column(nullable = false, unique = true) public String email;
        @Column(nullable = false) public String passwordHash;
        @Column(nullable = false) public String category;
        public int age;
        public String area;
        @Column(length = 1000) public String bio;
        public boolean verified;
        public String status;
        // Comma-separated preferences for minimal schema (shortcut: normalize into join tables if complex SQL filtering needed)
        @Column(length = 500) public String interests = "";
        @Column(length = 500) public String purposes = "";
        @Column(length = 300) public String traits = "";
        public String style = "Text & Voice";
        @Column(length = 300) public String availability = "";
        @Column(length = 300) public String languages = "English";
    }

    @Entity
    @Table(name = "connections")
    public static class ConnectionEntity {
        @Id public String id;
        public String userA;
        public String userB;
        public String requestedBy;
        public String status;
        public long requestedAt;
        public String favourites = ""; // comma-separated user IDs
    }

    @Entity
    @Table(name = "messages")
    public static class MessageEntity {
        @Id public String id;
        public String connectionId;
        public String senderId;
        public String type;
        @Column(length = 2000) public String content;
        public long sentAt;
        public boolean flagged;
        @Column(length = 1000) public String scamWarning;
    }

    @Entity
    @Table(name = "mentors")
    public static class MentorEntity {
        @Id public String userId;
        public String name;
        @Column(length = 500) public String expertise = "";
        public String education;
        @Column(length = 1000) public String experience;
        public String status;
    }

    @Entity
    @Table(name = "stories")
    public static class StoryEntity {
        @Id public String id;
        public String authorId;
        public String authorName;
        public String authorCategory;
        public String theme;
        public String title;
        @Column(length = 4000) public String body;
        public String status;
        public long createdAt;
    }

    @Entity
    @Table(name = "reports")
    public static class ReportEntity {
        @Id public String id;
        public String reporterId;
        public String targetType;
        public String targetId;
        public String reason;
        public String status;
        public long createdAt;
    }

    @Entity
    @Table(name = "blocks")
    public static class BlockEntity {
        @Id public String id; // blockerId + "_" + blockedId
        public String blockerId;
        public String blockedId;
        public long createdAt;
    }
}
