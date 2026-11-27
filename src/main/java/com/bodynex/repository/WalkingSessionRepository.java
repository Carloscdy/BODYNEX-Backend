package com.bodynex.repository;

import com.bodynex.entity.WalkingSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface WalkingSessionRepository extends JpaRepository<WalkingSession, Long> {

    List<WalkingSession> findByUserIdOrderByIdDesc(Long userId);

    // Needed by DashboardService (today's walking sessions)
    List<WalkingSession> findByUserIdAndStartTimeBetween(Long userId, LocalDateTime start, LocalDateTime end);
}
