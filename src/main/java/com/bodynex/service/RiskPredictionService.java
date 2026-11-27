package com.bodynex.service;

import com.bodynex.dto.response.RiskFactorDto;
import com.bodynex.dto.response.RiskPredictionResponse;
import com.bodynex.entity.*;
import com.bodynex.entity.enums.BmiCategory;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RiskPredictionService {

    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final BmiRecordRepository bmiRecordRepository;
    private final BloodPressureRecordRepository bpRepository;
    private final BloodSugarRecordRepository sugarRepository;
    private final SleepRecordRepository sleepRepository;

    public RiskPredictionResponse predict(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Long uid = user.getId();

        List<RiskFactorDto> factors = new ArrayList<>();

        // ---- BMI (weight 20) ----
        RiskFactorDto bmi = buildBmi(uid);
        factors.add(bmi);

        // ---- Blood Pressure (weight 30) ----
        RiskFactorDto bp = buildBp(uid);
        factors.add(bp);

        // ---- Blood Sugar (weight 25) ----
        RiskFactorDto sugar = buildSugar(uid);
        factors.add(sugar);

        // ---- Sleep (weight 15) ----
        RiskFactorDto sleep = buildSleep(uid);
        factors.add(sleep);

        // ---- Activity (weight 10) ----
        RiskFactorDto activity = buildActivity(uid);
        factors.add(activity);

        // ---- Weighted overall (renormalize over factors that have data) ----
        double weightedSum = 0, totalWeight = 0;
        weightedSum += factorContribution(bp, 30, factors); totalWeight += weightIfData(bp, 30);
        weightedSum += factorContribution(sugar, 25, factors); totalWeight += weightIfData(sugar, 25);
        weightedSum += factorContribution(bmi, 20, factors); totalWeight += weightIfData(bmi, 20);
        weightedSum += factorContribution(sleep, 15, factors); totalWeight += weightIfData(sleep, 15);
        weightedSum += factorContribution(activity, 10, factors); totalWeight += weightIfData(activity, 10);

        int overall = totalWeight == 0 ? 0 : (int) Math.round(weightedSum / totalWeight);
        String level = levelFor(overall);

        // ---- Overall recommendations: pick the 2–3 worst factors' advice ----
        List<String> topRecs = new ArrayList<>();
        factors.stream()
                .filter(RiskFactorDto::isHasData)
                .sorted((a, b) -> b.getScore() - a.getScore())
                .limit(3)
                .forEach(f -> topRecs.add(f.getRecommendation()));
        if (topRecs.isEmpty()) {
            topRecs.add("Start logging your BMI, blood pressure, sugar and sleep to get a personalized risk assessment.");
        }

        return RiskPredictionResponse.builder()
                .riskScore(overall)
                .riskLevel(level)
                .headline(headlineFor(level))
                .summary(summaryFor(level))
                .factors(factors)
                .recommendations(topRecs)
                .build();
    }

    // weight only counts if the factor has data
    private double weightIfData(RiskFactorDto f, double w) { return f.isHasData() ? w : 0; }
    private double factorContribution(RiskFactorDto f, double w, List<RiskFactorDto> all) {
        return f.isHasData() ? f.getScore() * w : 0;
    }

    // ---------------- BMI ----------------
    private RiskFactorDto buildBmi(Long uid) {
        Double bmiValue = null;
        Optional<BmiRecord> rec = bmiRecordRepository.findTopByUserIdOrderByRecordDateDescIdDesc(uid);
        if (rec.isPresent()) {
            bmiValue = rec.get().getBmiValue();
        } else {
            Optional<HealthProfile> p = healthProfileRepository.findByUserId(uid);
            if (p.isPresent() && p.get().getHeightCm() != null && p.get().getWeightKg() != null) {
                double m = p.get().getHeightCm() / 100.0;
                bmiValue = p.get().getWeightKg() / (m * m);
            }
        }
        if (bmiValue == null) {
            return noData("BMI");
        }
        int score; String status; String rec2;
        if (bmiValue < 18.5) {
            score = 45; status = "MODERATE";
            rec2 = "Your BMI is below the healthy range. Eat nutrient-rich meals regularly and add strength training to build healthy weight.";
        } else if (bmiValue < 25) {
            score = 10; status = "GOOD";
            rec2 = "Your BMI is in the healthy range. Great work — keep up your balanced diet and regular activity.";
        } else if (bmiValue < 30) {
            score = 55; status = "MODERATE";
            rec2 = "Your BMI is slightly high. Aim for 30 minutes of daily activity and reduce processed foods to return to a healthy range.";
        } else {
            score = 85; status = "HIGH";
            rec2 = "Your BMI is in the obese range, raising health risks. Consider a structured diet and exercise plan, and consult a doctor for guidance.";
        }
        return RiskFactorDto.builder().name("BMI").score(score).status(status)
                .recommendation(rec2).hasData(true).build();
    }

    // ---------------- Blood Pressure ----------------
    private RiskFactorDto buildBp(Long uid) {
        Optional<BloodPressureRecord> rec = bpRepository.findTopByUserIdOrderByRecordedAtDescIdDesc(uid);
        if (rec.isEmpty()) return noData("Blood Pressure");
        String s = rec.get().getStatus().name();
        int score; String status; String rec2;
        switch (s) {
            case "NORMAL":
                score = 12; status = "GOOD";
                rec2 = "Your blood pressure is normal. Maintain it with low-salt meals, regular exercise and good hydration.";
                break;
            case "ELEVATED":
                score = 45; status = "MODERATE";
                rec2 = "Your blood pressure is slightly elevated. Cut back on salt and caffeine, and add light daily exercise to bring it down.";
                break;
            case "LOW":
                score = 40; status = "MODERATE";
                rec2 = "Your blood pressure is low. Stay hydrated, avoid sudden standing, and eat balanced meals through the day.";
                break;
            default: // HIGH
                score = 85; status = "HIGH";
                rec2 = "Your blood pressure is high, a key heart-health risk. Reduce salt, manage stress, exercise regularly and consider seeing a doctor.";
        }
        return RiskFactorDto.builder().name("Blood Pressure").score(score).status(status)
                .recommendation(rec2).hasData(true).build();
    }

    // ---------------- Blood Sugar ----------------
    private RiskFactorDto buildSugar(Long uid) {
        Optional<BloodSugarRecord> rec = sugarRepository.findTopByUserIdOrderByRecordedAtDescIdDesc(uid);
        if (rec.isEmpty()) return noData("Blood Sugar");
        String s = rec.get().getStatus().name();
        int score; String status; String rec2;
        switch (s) {
            case "NORMAL":
                score = 12; status = "GOOD";
                rec2 = "Your blood sugar is in a healthy range. Keep eating balanced meals and limit sugary drinks and snacks.";
                break;
            case "PREDIABETES":
                score = 55; status = "MODERATE";
                rec2 = "Your blood sugar is in the prediabetes range. Cut refined sugar and carbs, exercise regularly, and monitor your levels.";
                break;
            case "LOW":
                score = 45; status = "MODERATE";
                rec2 = "Your blood sugar is low. Eat regular balanced meals and keep a quick sugar source handy to avoid dips.";
                break;
            default: // DIABETES
                score = 85; status = "HIGH";
                rec2 = "Your blood sugar is in the diabetic range. Follow a low-sugar diet, stay active, and consult a doctor for a management plan.";
        }
        return RiskFactorDto.builder().name("Blood Sugar").score(score).status(status)
                .recommendation(rec2).hasData(true).build();
    }

    // ---------------- Sleep ----------------
    private RiskFactorDto buildSleep(Long uid) {
        Optional<SleepRecord> rec = sleepRepository.findTopByUserIdOrderByIdDesc(uid);
        if (rec.isEmpty()) return noData("Sleep");
        int sleepScore = rec.get().getSleepScore(); // 0-100 higher = better
        int risk = 100 - sleepScore;                // invert: worse sleep = higher risk
        int score; String status; String rec2;
        if (sleepScore >= 85) {
            score = Math.min(risk, 15); status = "GOOD";
            rec2 = "Your sleep quality is excellent. Keep a consistent sleep schedule of 7–9 hours to maintain it.";
        } else if (sleepScore >= 70) {
            score = risk; status = "GOOD";
            rec2 = "Your sleep is good. Try to keep a regular bedtime and aim for a full 7–9 hours each night.";
        } else if (sleepScore >= 50) {
            score = risk; status = "MODERATE";
            rec2 = "Your sleep could improve. Set a fixed bedtime, avoid screens before bed, and target 7–9 hours of sleep.";
        } else {
            score = risk; status = "HIGH";
            rec2 = "Your sleep is poor, which affects overall health. Build a calming bedtime routine and aim for 7–9 hours consistently.";
        }
        return RiskFactorDto.builder().name("Sleep").score(score).status(status)
                .recommendation(rec2).hasData(true).build();
    }

    // ---------------- Activity (from latest sleep? no — from nothing yet; use placeholder) ----------------
    private RiskFactorDto buildActivity(Long uid) {
        // We don't have a dedicated recent-activity read here; treat as no-data unless you wire daily_tracking.
        // For now, mark no data so it doesn't skew the score. (Can be upgraded to read workout minutes.)
        return noData("Activity");
    }

    private RiskFactorDto noData(String name) {
        return RiskFactorDto.builder()
                .name(name).score(0).status("NO_DATA")
                .recommendation("No " + name.toLowerCase() + " data yet. Log it to include this in your risk assessment.")
                .hasData(false).build();
    }

    private String levelFor(int score) {
        if (score <= 33) return "LOW";
        if (score <= 66) return "MODERATE";
        return "HIGH";
    }
    private String headlineFor(String level) {
        switch (level) {
            case "LOW": return "Low Risk";
            case "MODERATE": return "Moderate Risk";
            default: return "High Risk";
        }
    }
    private String summaryFor(String level) {
        switch (level) {
            case "LOW": return "Great! You are doing well. Keep maintaining your healthy lifestyle.";
            case "MODERATE": return "Some health factors need attention. Small changes now can lower your risk.";
            default: return "Several health factors are elevated. Please review the recommendations and consider seeing a doctor.";
        }
    }
}