package com.bodynex.service;

import com.bodynex.dto.request.DailyTrackingRequest;
import com.bodynex.dto.response.DailyTrackingResponse;
import com.bodynex.entity.DailyTracking;
import com.bodynex.entity.User;
import com.bodynex.exception.BadRequestException;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.DailyTrackingRepository;
import com.bodynex.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DailyTrackingService {

    private static final double DEFAULT_WATER_GOAL = 3.0;
    private static final int    MEALS_GOAL   = 3;
    private static final int    WORKOUT_GOAL = 60;

    private final UserRepository userRepository;
    private final DailyTrackingRepository dailyTrackingRepository;

    private User user(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /** Water goal to show: the user's Settings goal, else the default. */
    private double waterGoalFor(User user) {
        return user.getWaterGoalL() != null ? user.getWaterGoalL() : DEFAULT_WATER_GOAL;
    }

    public DailyTrackingResponse saveOrUpdate(String email, DailyTrackingRequest req) {
        if (req.getTrackDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("Cannot save tracking for a future date");
        }

        User user = user(email);

        DailyTracking row = dailyTrackingRepository
                .findByUserIdAndTrackDate(user.getId(), req.getTrackDate())
                .orElseGet(DailyTracking::new);

        row.setUserId(user.getId());
        row.setTrackDate(req.getTrackDate());
        row.setWaterIntakeL(req.getWaterIntakeL() == null ? 0.0 : req.getWaterIntakeL());
        row.setWaterGoalL(waterGoalFor(user));          // user's goal, not hardcoded
        row.setMealsCount(req.getMealsCount() == null ? 0 : req.getMealsCount());
        row.setMealsGoal(MEALS_GOAL);
        row.setWorkoutMinutes(req.getWorkoutMinutes() == null ? 0 : req.getWorkoutMinutes());
        row.setWorkoutGoalMinutes(WORKOUT_GOAL);
        row.setMood(req.getMood());
        row.setSymptoms(req.getSymptoms());

        return toResponse(dailyTrackingRepository.save(row), waterGoalFor(user));
    }

    public DailyTrackingResponse getByDate(String email, LocalDate date) {
        User user = user(email);
        double waterGoal = waterGoalFor(user);
        return dailyTrackingRepository.findByUserIdAndTrackDate(user.getId(), date)
                .map(r -> toResponse(r, waterGoal))
                .orElseGet(() -> emptyFor(date, waterGoal));
    }

    private DailyTrackingResponse emptyFor(LocalDate date, double waterGoal) {
        return DailyTrackingResponse.builder()
                .id(null)
                .trackDate(date.toString())
                .waterIntakeL(0.0).waterGoalL(waterGoal)
                .mealsCount(0).mealsGoal(MEALS_GOAL)
                .workoutMinutes(0).workoutGoalMinutes(WORKOUT_GOAL)
                .mood(null).symptoms(null)
                .build();
    }

    private DailyTrackingResponse toResponse(DailyTracking r, double waterGoal) {
        return DailyTrackingResponse.builder()
                .id(r.getId())
                .trackDate(r.getTrackDate().toString())
                .waterIntakeL(r.getWaterIntakeL())
                .waterGoalL(waterGoal)                    // always the current user goal
                .mealsCount(r.getMealsCount())
                .mealsGoal(r.getMealsGoal())
                .workoutMinutes(r.getWorkoutMinutes())
                .workoutGoalMinutes(r.getWorkoutGoalMinutes())
                .mood(r.getMood() == null ? null : r.getMood().name())
                .symptoms(r.getSymptoms())
                .build();
    }
}