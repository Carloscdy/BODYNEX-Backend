package com.bodynex.service;

import com.bodynex.dto.request.BmiRequest;
import com.bodynex.dto.response.BmiResponse;
import com.bodynex.entity.BmiRecord;
import com.bodynex.entity.User;
import com.bodynex.entity.enums.BmiCategory;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.BmiRecordRepository;
import com.bodynex.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BmiService {

    private final UserRepository userRepository;
    private final BmiRecordRepository bmiRecordRepository;

    private Long userId(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return user.getId();
    }

    public BmiResponse save(String email, BmiRequest req) {
        double bmi = round1(compute(req.getHeightCm(), req.getWeightKg()));
        BmiCategory category = categorize(bmi);

        BmiRecord record = BmiRecord.builder()
                .userId(userId(email))
                .heightCm(req.getHeightCm())
                .weightKg(req.getWeightKg())
                .bmiValue(bmi)
                .category(category)
                .recordDate(LocalDate.now())
                .build();

        return toResponse(bmiRecordRepository.save(record));
    }

    public List<BmiResponse> history(String email) {
        return bmiRecordRepository
                .findByUserIdOrderByRecordDateDescIdDesc(userId(email))
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public void delete(String email, Long id) {
        BmiRecord record = bmiRecordRepository.findByIdAndUserId(id, userId(email))
                .orElseThrow(() -> new ResourceNotFoundException("BMI record not found"));
        bmiRecordRepository.delete(record);
    }

    private double compute(double heightCm, double weightKg) {
        double m = heightCm / 100.0;
        return weightKg / (m * m);
    }

    private BmiCategory categorize(double bmi) {
        if (bmi < 18.5) return BmiCategory.UNDERWEIGHT;
        if (bmi < 25)   return BmiCategory.NORMAL;
        if (bmi < 30)   return BmiCategory.OVERWEIGHT;
        return BmiCategory.OBESE;
    }

    private double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    private BmiResponse toResponse(BmiRecord r) {
        return BmiResponse.builder()
                .id(r.getId())
                .heightCm(r.getHeightCm())
                .weightKg(r.getWeightKg())
                .bmiValue(r.getBmiValue())
                .category(r.getCategory().name())
                .recordDate(r.getRecordDate().toString())
                .build();
    }
}
