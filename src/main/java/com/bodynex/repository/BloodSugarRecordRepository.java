package com.bodynex.repository;

import com.bodynex.entity.BloodSugarRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BloodSugarRecordRepository extends JpaRepository<BloodSugarRecord, Long> {
    Optional<BloodSugarRecord> findTopByUserIdOrderByRecordedAtDescIdDesc(Long userId);
    List<BloodSugarRecord> findByUserIdOrderByRecordedAtDescIdDesc(Long userId);
}