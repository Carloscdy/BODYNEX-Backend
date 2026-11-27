package com.bodynex.service;

import com.bodynex.dto.request.BpRequest;
import com.bodynex.dto.request.SugarRequest;
import com.bodynex.dto.response.BpResponse;
import com.bodynex.dto.response.SugarResponse;
import com.bodynex.entity.BloodPressureRecord;
import com.bodynex.entity.BloodSugarRecord;
import com.bodynex.entity.User;
import com.bodynex.entity.enums.BpStatus;
import com.bodynex.entity.enums.SugarContext;
import com.bodynex.entity.enums.SugarStatus;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.BloodPressureRecordRepository;
import com.bodynex.repository.BloodSugarRecordRepository;
import com.bodynex.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HealthMonitorService {

    private final UserRepository userRepository;
    private final BloodPressureRecordRepository bpRepository;
    private final BloodSugarRecordRepository sugarRepository;

    private Long userId(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return user.getId();
    }

    // ---------- Blood Pressure ----------
    public BpResponse saveBp(String email, BpRequest req) {
        BpStatus status = classifyBp(req.getSystolic(), req.getDiastolic());
        BloodPressureRecord record = BloodPressureRecord.builder()
                .userId(userId(email))
                .systolic(req.getSystolic())
                .diastolic(req.getDiastolic())
                .pulse(req.getPulse())
                .status(status)
                .recordedAt(LocalDateTime.now())
                .build();
        return toBpResponse(bpRepository.save(record));
    }

    public List<BpResponse> bpHistory(String email) {
        return bpRepository.findByUserIdOrderByRecordedAtDescIdDesc(userId(email))
                .stream().map(this::toBpResponse).collect(Collectors.toList());
    }

    /** AHA-based classification using BOTH systolic and diastolic. */
    private BpStatus classifyBp(int sys, int dia) {
        if (sys < 90 || dia < 60) return BpStatus.LOW;
        if (sys >= 130 || dia >= 80) return BpStatus.HIGH;
        if (sys >= 120) return BpStatus.ELEVATED;   // 120–129 and dia < 80
        return BpStatus.NORMAL;                      // < 120 and < 80
    }

    // ---------- Blood Sugar ----------
    public SugarResponse saveSugar(String email, SugarRequest req) {
        SugarStatus status = classifySugar(req.getSugarLevel(), req.getContext());
        BloodSugarRecord record = BloodSugarRecord.builder()
                .userId(userId(email))
                .sugarLevel(req.getSugarLevel())
                .context(req.getContext())
                .status(status)
                .recordedAt(LocalDateTime.now())
                .build();
        return toSugarResponse(sugarRepository.save(record));
    }

    public List<SugarResponse> sugarHistory(String email) {
        return sugarRepository.findByUserIdOrderByRecordedAtDescIdDesc(userId(email))
                .stream().map(this::toSugarResponse).collect(Collectors.toList());
    }

    /** Standard fasting / post-prandial (also used for RANDOM) thresholds, plus hypoglycemia. */
    private SugarStatus classifySugar(int value, SugarContext context) {
        if (value < 70) return SugarStatus.LOW; // hypoglycemia regardless of context
        if (context == SugarContext.FASTING) {
            if (value < 100) return SugarStatus.NORMAL;
            if (value <= 125) return SugarStatus.PREDIABETES;
            return SugarStatus.DIABETES;
        } else { // POST_PRANDIAL or RANDOM
            if (value < 140) return SugarStatus.NORMAL;
            if (value <= 199) return SugarStatus.PREDIABETES;
            return SugarStatus.DIABETES;
        }
    }

    private BpResponse toBpResponse(BloodPressureRecord r) {
        return BpResponse.builder()
                .id(r.getId()).systolic(r.getSystolic()).diastolic(r.getDiastolic())
                .pulse(r.getPulse()).status(r.getStatus().name())
                .recordedAt(r.getRecordedAt().toString())
                .build();
    }

    private SugarResponse toSugarResponse(BloodSugarRecord r) {
        return SugarResponse.builder()
                .id(r.getId()).sugarLevel(r.getSugarLevel())
                .context(r.getContext().name()).status(r.getStatus().name())
                .recordedAt(r.getRecordedAt().toString())
                .build();
    }
}