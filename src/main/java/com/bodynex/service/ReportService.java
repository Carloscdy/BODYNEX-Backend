package com.bodynex.service;

import com.bodynex.dto.response.FullReportResponse;
import com.bodynex.dto.response.RiskPredictionResponse;
import com.bodynex.entity.*;
import com.bodynex.entity.enums.BmiCategory;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final BmiRecordRepository bmiRecordRepository;
    private final BloodPressureRecordRepository bpRepository;
    private final BloodSugarRecordRepository sugarRepository;
    private final SleepRecordRepository sleepRepository;
    private final RiskPredictionService riskPredictionService;

    public FullReportResponse getReport(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Long uid = user.getId();

        RiskPredictionResponse risk = riskPredictionService.predict(email);

        // Profile snapshot
        Optional<HealthProfile> profile = healthProfileRepository.findByUserId(uid);
        Integer age = profile.map(HealthProfile::getAge).orElse(null);
        String gender = profile.map(p -> p.getGender() == null ? null : p.getGender().name()).orElse(null);

        // BMI (latest record or from profile)
        Double bmiValue = null; String bmiCategory = null;
        Optional<BmiRecord> bmi = bmiRecordRepository.findTopByUserIdOrderByRecordDateDescIdDesc(uid);
        if (bmi.isPresent()) {
            bmiValue = bmi.get().getBmiValue();
            bmiCategory = bmi.get().getCategory().name();
        } else if (profile.isPresent() && profile.get().getHeightCm() != null && profile.get().getWeightKg() != null) {
            double m = profile.get().getHeightCm() / 100.0;
            bmiValue = Math.round((profile.get().getWeightKg() / (m * m)) * 10.0) / 10.0;
            bmiCategory = categorize(bmiValue);
        }

        // BP
        String bp = null, bpStatus = null;
        Optional<BloodPressureRecord> bpRec = bpRepository.findTopByUserIdOrderByRecordedAtDescIdDesc(uid);
        if (bpRec.isPresent()) {
            bp = bpRec.get().getSystolic() + "/" + bpRec.get().getDiastolic();
            bpStatus = bpRec.get().getStatus().name();
        }

        // Sugar
        String sugar = null, sugarStatus = null;
        Optional<BloodSugarRecord> sugarRec = sugarRepository.findTopByUserIdOrderByRecordedAtDescIdDesc(uid);
        if (sugarRec.isPresent()) {
            String ctx = sugarRec.get().getContext().name();
            String ctxShort = ctx.equals("FASTING") ? "Fasting" : ctx.equals("POST_PRANDIAL") ? "PP" : "Random";
            sugar = sugarRec.get().getSugarLevel() + " mg/dL (" + ctxShort + ")";
            sugarStatus = sugarRec.get().getStatus().name();
        }

        // Sleep
        Integer sleepMinutes = null; String sleepQuality = null;
        Optional<SleepRecord> sleep = sleepRepository.findTopByUserIdOrderByIdDesc(uid);
        if (sleep.isPresent()) {
            sleepMinutes = sleep.get().getTotalMinutes();
            sleepQuality = sleep.get().getQuality().name();
        }

        return FullReportResponse.builder()
                .fullName(user.getFullName())
                .generatedAt(LocalDateTime.now().toString())
                .riskScore(risk.getRiskScore())
                .riskLevel(risk.getRiskLevel())
                .headline(risk.getHeadline())
                .summary(risk.getSummary())
                .age(age)
                .gender(gender)
                .bmiValue(bmiValue)
                .bmiCategory(bmiCategory)
                .bloodPressure(bp)
                .bloodPressureStatus(bpStatus)
                .bloodSugar(sugar)
                .bloodSugarStatus(sugarStatus)
                .sleepMinutes(sleepMinutes)
                .sleepQuality(sleepQuality)
                .factors(risk.getFactors())
                .recommendations(risk.getRecommendations())
                .build();
    }

    private String categorize(double bmi) {
        if (bmi < 18.5) return "UNDERWEIGHT";
        if (bmi < 25) return "NORMAL";
        if (bmi < 30) return "OVERWEIGHT";
        return "OBESE";
    }
}
