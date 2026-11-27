package com.bodynex.repository;

import com.bodynex.entity.DailyTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface DailyTrackingRepository extends JpaRepository<DailyTracking, Long> {
    Optional<DailyTracking> findByUserIdAndTrackDate(Long userId, LocalDate trackDate);
}
