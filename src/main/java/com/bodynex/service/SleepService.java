package com.bodynex.service;

import com.bodynex.dto.request.SleepRequest;
import com.bodynex.dto.response.SleepResponse;
import com.bodynex.entity.SleepRecord;
import com.bodynex.entity.User;
import com.bodynex.entity.enums.SleepQuality;
import com.bodynex.entity.enums.SleepSource;
import com.bodynex.exception.BadRequestException;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.SleepRecordRepository;
import com.bodynex.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SleepService {

    private static final double DEEP_PCT  = 0.20;
    private static final double REM_PCT   = 0.22;
    private static final double AWAKE_PCT = 0.08;

    private final UserRepository userRepository;
    private final SleepRecordRepository sleepRecordRepository;

    private User user(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public SleepResponse save(String email, SleepRequest req) {
        LocalDateTime start = req.getSleepStart();
        LocalDateTime end = req.getSleepEnd();

        System.out.println("[SLEEP] received start=" + start + " end=" + end + " for " + email);

        // If end <= start, wake time is next day
        if (!end.isAfter(start)) {
            end = end.plusDays(1);
        }

        long totalMinutes = Duration.between(start, end).toMinutes();
        if (totalMinutes < 30) {
            throw new BadRequestException("Sleep duration is too short");
        }
        if (totalMinutes > 16 * 60) {
            throw new BadRequestException("Sleep duration is unrealistically long");
        }

        // --- split into stages ---
        int awake = (int) Math.round(totalMinutes * AWAKE_PCT);
        int actualSleep = (int) totalMinutes - awake;
        int deep = (int) Math.round(actualSleep * DEEP_PCT);
        int rem  = (int) Math.round(actualSleep * REM_PCT);
        int light = actualSleep - deep - rem;

        int score = computeSleepScore((int) totalMinutes, deep, actualSleep);
        SleepQuality quality = qualityFor(score);
        SleepSource source = req.getSource() == null ? SleepSource.MANUAL : req.getSource();

        Long uid = user(email).getId();
        LocalDate sleepDate = end.toLocalDate();

        // One row per night: update if exists, else create
        SleepRecord record = sleepRecordRepository
                .findByUserIdAndSleepDate(uid, sleepDate)
                .orElseGet(SleepRecord::new);

        record.setUserId(uid);
        record.setSleepDate(sleepDate);
        record.setSleepStart(start);
        record.setSleepEnd(end);
        record.setTotalMinutes((int) totalMinutes);
        record.setDeepSleepMinutes(deep);
        record.setLightSleepMinutes(light);
        record.setRemSleepMinutes(rem);
        record.setAwakeMinutes(awake);
        record.setSleepScore(score);
        record.setQuality(quality);
        record.setSource(source);

        SleepRecord saved = sleepRecordRepository.save(record);
        System.out.println("[SLEEP] saved id=" + saved.getId()
                + " sleepDate=" + saved.getSleepDate()
                + " totalMin=" + saved.getTotalMinutes());

        return toResponse(saved);
    }

    public List<SleepResponse> history(String email) {
        return sleepRecordRepository.findByUserIdOrderByIdDesc(user(email).getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private int computeSleepScore(int totalMinutes, int deepMinutes, int actualSleep) {
        double hours = totalMinutes / 60.0;

        double durationScore;
        if (hours >= 7 && hours <= 9) {
            durationScore = 70;
        } else if (hours < 7) {
            durationScore = Math.max(0, 70 - (7 - hours) * 17.5);
        } else {
            durationScore = Math.max(40, 70 - (hours - 9) * 10);
        }

        double deepRatio = actualSleep == 0 ? 0 : (double) deepMinutes / actualSleep;
        double deepScore = Math.min(30, (deepRatio / 0.18) * 30);

        int total = (int) Math.round(durationScore + deepScore);
        return Math.max(0, Math.min(100, total));
    }

    private SleepQuality qualityFor(int score) {
        if (score >= 85) return SleepQuality.EXCELLENT;
        if (score >= 70) return SleepQuality.GOOD;
        if (score >= 50) return SleepQuality.FAIR;
        return SleepQuality.POOR;
    }

    private SleepResponse toResponse(SleepRecord r) {
        return SleepResponse.builder()
                .id(r.getId())
                .sleepDate(r.getSleepDate().toString())
                .sleepStart(r.getSleepStart().toString())
                .sleepEnd(r.getSleepEnd().toString())
                .totalMinutes(r.getTotalMinutes())
                .deepSleepMinutes(r.getDeepSleepMinutes())
                .lightSleepMinutes(r.getLightSleepMinutes())
                .remSleepMinutes(r.getRemSleepMinutes())
                .awakeMinutes(r.getAwakeMinutes())
                .sleepScore(r.getSleepScore())
                .quality(r.getQuality().name())
                .source(r.getSource().name())
                .build();
    }
}