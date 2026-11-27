package com.bodynex.service;

import com.bodynex.dto.response.DashboardResponse;
import com.bodynex.entity.*;
import com.bodynex.entity.enums.BmiCategory;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    // Used only when the user hasn't set their own goals in Settings
    private static final double DEFAULT_WATER_GOAL    = 3.0;
    private static final double DEFAULT_CALORIES_GOAL = 500.0;
    private static final double DEFAULT_STEPS_GOAL    = 10000.0;

    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final BmiRecordRepository bmiRecordRepository;
    private final DailyTrackingRepository dailyTrackingRepository;
    private final SleepRecordRepository sleepRecordRepository;
    private final WalkingSessionRepository walkingSessionRepository;
    private final BloodPressureRecordRepository bloodPressureRecordRepository;

    public DashboardResponse getDashboard(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Long uid = user.getId();
        LocalDate today = LocalDate.now();

        // ---- BMI: latest record, else compute from profile, else null ----
        Double bmiValue = null;
        BmiCategory bmiCategory = null;
        Optional<BmiRecord> bmi = bmiRecordRepository.findTopByUserIdOrderByRecordDateDescIdDesc(uid);
        if (bmi.isPresent()) {
            bmiValue = bmi.get().getBmiValue();
            bmiCategory = bmi.get().getCategory();
        } else {
            Optional<HealthProfile> profile = healthProfileRepository.findByUserId(uid);
            if (profile.isPresent() && profile.get().getHeightCm() != null && profile.get().getWeightKg() != null) {
                bmiValue = computeBmi(profile.get().getHeightCm(), profile.get().getWeightKg());
                bmiCategory = categorize(bmiValue);
            }
        }

        // ---- Daily tracking: today's row, else defaults ----
        Optional<DailyTracking> daily = dailyTrackingRepository.findByUserIdAndTrackDate(uid, today);
        double waterIntake = daily.map(DailyTracking::getWaterIntakeL).orElse(0.0);
        Integer mealsCount = daily.map(DailyTracking::getMealsCount).orElse(0);
        Integer mealsGoal  = daily.map(DailyTracking::getMealsGoal).orElse(3);
        Integer workoutMin = daily.map(DailyTracking::getWorkoutMinutes).orElse(0);
        Integer workoutGoal= daily.map(DailyTracking::getWorkoutGoalMinutes).orElse(60);
        String mood        = daily.map(d -> d.getMood() == null ? null : d.getMood().name()).orElse(null);

        // ---- User goals (Settings) take priority, then today's row, then defaults ----
        double waterGoal = user.getWaterGoalL() != null
                ? user.getWaterGoalL()
                : daily.map(DailyTracking::getWaterGoalL).orElse(DEFAULT_WATER_GOAL);
        double caloriesGoal = user.getCalorieGoal() != null
                ? user.getCalorieGoal()
                : DEFAULT_CALORIES_GOAL;
        double stepsGoal = user.getStepGoal() != null
                ? user.getStepGoal().doubleValue()
                : DEFAULT_STEPS_GOAL;

        // ---- Sleep: latest recorded night ----
        Optional<SleepRecord> sleep = sleepRecordRepository.findTopByUserIdOrderByIdDesc(uid);
        Integer sleepMinutes = sleep.map(SleepRecord::getTotalMinutes).orElse(null);
        Integer sleepScore   = sleep.map(SleepRecord::getSleepScore).orElse(null);
        String sleepQuality  = sleep.map(s -> s.getQuality().name()).orElse(null);

        // ---- Steps / distance / calories: sum of today's walking sessions ----
        LocalDateTime dayStart = today.atStartOfDay();
        LocalDateTime dayEnd   = today.plusDays(1).atStartOfDay();
        List<WalkingSession> walks = walkingSessionRepository
                .findByUserIdAndStartTimeBetween(uid, dayStart, dayEnd);
        int steps = 0;
        double distanceKm = 0.0;
        double caloriesBurned = 0.0;
        for (WalkingSession w : walks) {
            steps += w.getSteps() == null ? 0 : w.getSteps();
            distanceKm += w.getDistanceKm() == null ? 0 : w.getDistanceKm();
            caloriesBurned += w.getCaloriesBurned() == null ? 0 : w.getCaloriesBurned();
        }

        // ---- Blood pressure: latest reading ----
        Optional<BloodPressureRecord> bp = bloodPressureRecordRepository
                .findTopByUserIdOrderByRecordedAtDescIdDesc(uid);
        Integer bpSys = bp.map(BloodPressureRecord::getSystolic).orElse(null);
        Integer bpDia = bp.map(BloodPressureRecord::getDiastolic).orElse(null);
        String bpStatus = bp.map(b -> b.getStatus().name()).orElse(null);

        // ---- Health score (uses the user's own goals) ----
        int score = computeHealthScore(bmiValue, waterIntake, waterGoal,
                sleepScore, steps, stepsGoal, bpStatus, daily.isPresent(), !walks.isEmpty());

        return DashboardResponse.builder()
                .greetingName(user.getFullName())
                .healthScore(score)
                .healthScoreStatus(statusFor(score))
                .bmiValue(bmiValue == null ? null : round1(bmiValue))
                .bmiCategory(bmiCategory == null ? null : bmiCategory.name())
                .steps(steps)
                .distanceKm(round1(distanceKm))
                .sleepMinutes(sleepMinutes)
                .sleepScore(sleepScore)
                .sleepQuality(sleepQuality)
                .bloodPressureSystolic(bpSys)
                .bloodPressureDiastolic(bpDia)
                .bloodPressureStatus(bpStatus)
                .waterIntakeL(round1(waterIntake))
                .waterGoalL(round1(waterGoal))
                .caloriesBurned(round1(caloriesBurned))
                .caloriesGoal(round1(caloriesGoal))
                .mealsCount(mealsCount)
                .mealsGoal(mealsGoal)
                .workoutMinutes(workoutMin)
                .workoutGoalMinutes(workoutGoal)
                .mood(mood)
                .build();
    }

    private double computeBmi(double heightCm, double weightKg) {
        double m = heightCm / 100.0;
        return weightKg / (m * m);
    }

    private BmiCategory categorize(double bmi) {
        if (bmi < 18.5) return BmiCategory.UNDERWEIGHT;
        if (bmi < 25)   return BmiCategory.NORMAL;
        if (bmi < 30)   return BmiCategory.OVERWEIGHT;
        return BmiCategory.OBESE;
    }

    private int computeHealthScore(Double bmi, double waterIntake, double waterGoal,
                                   Integer sleepScore, int steps, double stepsGoal,
                                   String bpStatus, boolean hasDailyRow, boolean hasWalkData) {
        double points = 0, max = 0;

        if (bmi != null) {
            double s;
            if (bmi < 18.5)      s = 15;
            else if (bmi < 25)   s = 25;
            else if (bmi < 30)   s = 15;
            else                 s = 8;
            points += s; max += 25;
        }
        if (hasDailyRow && waterGoal > 0) {
            double ratio = Math.min(1.0, waterIntake / waterGoal);
            points += ratio * 20; max += 20;
        }
        if (sleepScore != null) {
            points += (sleepScore / 100.0) * 25; max += 25;
        }
        if (hasWalkData && stepsGoal > 0) {
            double ratio = Math.min(1.0, steps / stepsGoal);
            points += ratio * 20; max += 20;
        }
        if (bpStatus != null) {
            points += "NORMAL".equals(bpStatus) ? 10 : 5;
            max += 10;
        }

        if (max == 0) return 0;
        return (int) Math.round(points / max * 100);
    }

    private String statusFor(int score) {
        if (score == 0)  return "No data yet";
        if (score >= 85) return "Excellent";
        if (score >= 70) return "Good";
        if (score >= 50) return "Fair";
        return "Poor";
    }

    private double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}