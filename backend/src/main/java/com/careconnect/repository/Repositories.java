package com.careconnect.repository;

import com.careconnect.entity.Entities.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public class Repositories {
    public interface UserRepo extends JpaRepository<UserEntity, String> {
        Optional<UserEntity> findByEmailIgnoreCase(String email);
    }

    public interface ConnectionRepo extends JpaRepository<ConnectionEntity, String> {
        List<ConnectionEntity> findByUserAOrUserB(String userA, String userB);
    }

    public interface MessageRepo extends JpaRepository<MessageEntity, String> {
        List<MessageEntity> findByConnectionIdOrderBySentAtAsc(String connectionId);
    }

    public interface MentorRepo extends JpaRepository<MentorEntity, String> {}

    public interface StoryRepo extends JpaRepository<StoryEntity, String> {
        List<StoryEntity> findAllByOrderByCreatedAtDesc();
    }

    public interface ReportRepo extends JpaRepository<ReportEntity, String> {
        List<ReportEntity> findAllByOrderByCreatedAtDesc();
    }

    public interface BlockRepo extends JpaRepository<BlockEntity, String> {}
}
