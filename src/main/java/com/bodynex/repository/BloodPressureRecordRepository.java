package com.bodynex.repository;

import com.bodynex.entity.BloodPressureRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BloodPressureRecordRepository extends JpaRepository<BloodPressureRecord, Long> {
    Optional<BloodPressureRecord> findTopByUserIdOrderByRecordedAtDescIdDesc(Long userId);
    List<BloodPressureRecord> findByUserIdOrderByRecordedAtDescIdDesc(Long userId);
}
