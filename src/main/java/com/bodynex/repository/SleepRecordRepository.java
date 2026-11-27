package com.bodynex.repository;

import com.bodynex.entity.SleepRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SleepRecordRepository extends JpaRepository<SleepRecord, Long> {
    Optional<SleepRecord> findTopByUserIdOrderBySleepDateDescIdDesc(Long userId);
    Optional<SleepRecord> findTopByUserIdOrderByIdDesc(Long userId);   // NEW
    List<SleepRecord> findByUserIdOrderByIdDesc(Long userId);          // NEW (history newest-first by save order)
    List<SleepRecord> findByUserIdOrderBySleepDateDescIdDesc(Long userId);
    Optional<SleepRecord> findByUserIdAndSleepDate(Long userId, LocalDate sleepDate);
}