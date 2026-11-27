package com.bodynex.repository;

import com.bodynex.entity.BmiRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BmiRecordRepository extends JpaRepository<BmiRecord, Long> {
    Optional<BmiRecord> findTopByUserIdOrderByRecordDateDescIdDesc(Long userId);
    List<BmiRecord> findByUserIdOrderByRecordDateDescIdDesc(Long userId);
    Optional<BmiRecord> findByIdAndUserId(Long id, Long userId);
}