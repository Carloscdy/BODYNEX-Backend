package com.bodynex.service;

import com.bodynex.dto.request.GoalsRequest;
import com.bodynex.dto.response.GoalsResponse;
import com.bodynex.entity.User;
import com.bodynex.exception.BadRequestException;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SettingsService {

    public static final double DEFAULT_WATER = 3.0;
    public static final double DEFAULT_CALORIES = 500.0;
    public static final int DEFAULT_STEPS = 10000;
    public static final double DEFAULT_SLEEP = 8.0;

    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final BmiRecordRepository bmiRecordRepository;
    private final DailyTrackingRepository dailyTrackingRepository;
    private final SleepRecordRepository sleepRecordRepository;
    private final WalkingSessionRepository walkingSessionRepository;
    private final BloodPressureRecordRepository bpRepository;
    private final ReminderRepository reminderRepository;
    private final FamilyMemberRepository familyRepository;
    private final NotificationRepository notificationRepository;

    private User user(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public GoalsResponse getGoals(String email) {
        User u = user(email);
        return GoalsResponse.builder()
                .waterGoalL(u.getWaterGoalL() == null ? DEFAULT_WATER : u.getWaterGoalL())
                .calorieGoal(u.getCalorieGoal() == null ? DEFAULT_CALORIES : u.getCalorieGoal())
                .stepGoal(u.getStepGoal() == null ? DEFAULT_STEPS : u.getStepGoal())
                .sleepGoalHours(u.getSleepGoalHours() == null ? DEFAULT_SLEEP : u.getSleepGoalHours())
                .build();
    }

    public GoalsResponse updateGoals(String email, GoalsRequest req) {
        User u = user(email);

        if (req.getWaterGoalL() != null) {
            if (req.getWaterGoalL() < 0.5 || req.getWaterGoalL() > 10)
                throw new BadRequestException("Water goal must be between 0.5 and 10 litres");
            u.setWaterGoalL(req.getWaterGoalL());
        }
        if (req.getCalorieGoal() != null) {
            if (req.getCalorieGoal() < 50 || req.getCalorieGoal() > 5000)
                throw new BadRequestException("Calorie goal must be between 50 and 5000");
            u.setCalorieGoal(req.getCalorieGoal());
        }
        if (req.getStepGoal() != null) {
            if (req.getStepGoal() < 500 || req.getStepGoal() > 100000)
                throw new BadRequestException("Step goal must be between 500 and 100000");
            u.setStepGoal(req.getStepGoal());
        }
        if (req.getSleepGoalHours() != null) {
            if (req.getSleepGoalHours() < 3 || req.getSleepGoalHours() > 14)
                throw new BadRequestException("Sleep goal must be between 3 and 14 hours");
            u.setSleepGoalHours(req.getSleepGoalHours());
        }

        userRepository.save(u);
        return getGoals(email);
    }

    /** Deletes the user and every record belonging to them. */
    @Transactional
    public void deleteAccount(String email) {
        User u = user(email);
        Long uid = u.getId();

        reminderRepository.deleteAll(reminderRepository.findByUserIdOrderByIdDesc(uid));
        walkingSessionRepository.deleteAll(walkingSessionRepository.findByUserIdOrderByIdDesc(uid));
        bmiRecordRepository.deleteAll(bmiRecordRepository.findByUserIdOrderByRecordDateDescIdDesc(uid));
        notificationRepository.deleteAll(notificationRepository.findByUserIdOrderByIdDesc(uid));
        familyRepository.deleteAll(familyRepository.findByHeadUserIdOrderByIdDesc(uid));

        healthProfileRepository.findByUserId(uid).ifPresent(healthProfileRepository::delete);

        userRepository.delete(u);
    }
}
