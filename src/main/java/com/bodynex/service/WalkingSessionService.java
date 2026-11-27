package com.bodynex.service;

import com.bodynex.dto.request.WalkingSessionRequest;
import com.bodynex.dto.response.WalkingSessionResponse;
import com.bodynex.entity.User;
import com.bodynex.entity.WalkingSession;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.UserRepository;
import com.bodynex.repository.WalkingSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WalkingSessionService {

    private final UserRepository userRepository;
    private final WalkingSessionRepository walkingSessionRepository;

    private Long uid(String email) {
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return u.getId();
    }

    public WalkingSessionResponse save(String email, WalkingSessionRequest req) {
        int duration = req.getDurationSeconds() == null ? 0 : req.getDurationSeconds();
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusSeconds(duration);

        WalkingSession s = WalkingSession.builder()
                .userId(uid(email))
                .startTime(start)
                .endTime(end)
                .durationSeconds(duration)
                .steps(req.getSteps() == null ? 0 : req.getSteps())
                .distanceKm(req.getDistanceKm() == null ? 0.0 : req.getDistanceKm())
                .caloriesBurned(req.getCaloriesBurned() == null ? 0.0 : req.getCaloriesBurned())
                .routePolyline(req.getRoutePolyline())
                .build();

        return toResponse(walkingSessionRepository.save(s));
    }

    public List<WalkingSessionResponse> history(String email) {
        return walkingSessionRepository.findByUserIdOrderByIdDesc(uid(email))
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private WalkingSessionResponse toResponse(WalkingSession s) {
        return WalkingSessionResponse.builder()
                .id(s.getId())
                .startTime(s.getStartTime() == null ? null : s.getStartTime().toString())
                .endTime(s.getEndTime() == null ? null : s.getEndTime().toString())
                .durationSeconds(s.getDurationSeconds())
                .steps(s.getSteps())
                .distanceKm(s.getDistanceKm())
                .caloriesBurned(s.getCaloriesBurned())
                .routePolyline(s.getRoutePolyline())
                .build();
    }
}