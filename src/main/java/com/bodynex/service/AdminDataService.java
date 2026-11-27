package com.bodynex.service;

import com.bodynex.dto.request.BroadcastRequest;
import com.bodynex.dto.response.*;
import com.bodynex.entity.*;
import com.bodynex.entity.enums.AccountStatus;
import com.bodynex.entity.enums.Role;
import com.bodynex.exception.BadRequestException;
import com.bodynex.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminDataService {

    private final UserRepository userRepository;
    private final BmiRecordRepository bmiRecordRepository;
    private final BloodPressureRecordRepository bpRepository;
    private final SleepRecordRepository sleepRepository;
    private final WalkingSessionRepository walkingRepository;
    private final ReminderRepository reminderRepository;
    private final NotificationRepository notificationRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final PushNotificationService pushNotificationService;

    /** userId -> user, so we can label records without N queries. */
    private Map<Long, User> userMap() {
        return userRepository.findAll().stream()
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
    }

    // ==================== HEALTH DATA ====================

    public List<AdminHealthRecordResponse> allHealthRecords() {
        Map<Long, User> users = userMap();
        List<AdminHealthRecordResponse> out = new ArrayList<>();

        for (BmiRecord r : bmiRecordRepository.findAll()) {
            User u = users.get(r.getUserId());
            out.add(AdminHealthRecordResponse.builder()
                    .id(r.getId())
                    .userId(r.getUserId())
                    .userName(u == null ? "—" : u.getFullName())
                    .userEmail(u == null ? "—" : u.getEmail())
                    .recordType("BMI")
                    .value(r.getBmiValue() == null ? "—"
                            : String.format(Locale.US, "%.1f", r.getBmiValue()))
                    .status(r.getCategory() == null ? null : r.getCategory().name())
                    .recordedAt(r.getRecordDate() == null ? null : r.getRecordDate().toString())
                    .build());
        }

        for (BloodPressureRecord r : bpRepository.findAll()) {
            User u = users.get(r.getUserId());
            out.add(AdminHealthRecordResponse.builder()
                    .id(r.getId())
                    .userId(r.getUserId())
                    .userName(u == null ? "—" : u.getFullName())
                    .userEmail(u == null ? "—" : u.getEmail())
                    .recordType("BLOOD_PRESSURE")
                    .value(r.getSystolic() + "/" + r.getDiastolic() + " mmHg")
                    .status(r.getStatus() == null ? null : r.getStatus().name())
                    .recordedAt(r.getRecordedAt() == null ? null : r.getRecordedAt().toString())
                    .build());
        }

        for (SleepRecord r : sleepRepository.findAll()) {
            User u = users.get(r.getUserId());
            int mins = r.getTotalMinutes() == null ? 0 : r.getTotalMinutes();
            out.add(AdminHealthRecordResponse.builder()
                    .id(r.getId())
                    .userId(r.getUserId())
                    .userName(u == null ? "—" : u.getFullName())
                    .userEmail(u == null ? "—" : u.getEmail())
                    .recordType("SLEEP")
                    .value(String.format(Locale.US, "%dh %dm", mins / 60, mins % 60))
                    .status(r.getQuality() == null ? null : r.getQuality().name())
                    .recordedAt(null)
                    .build());
        }

        for (WalkingSession r : walkingRepository.findAll()) {
            User u = users.get(r.getUserId());
            out.add(AdminHealthRecordResponse.builder()
                    .id(r.getId())
                    .userId(r.getUserId())
                    .userName(u == null ? "—" : u.getFullName())
                    .userEmail(u == null ? "—" : u.getEmail())
                    .recordType("WALKING")
                    .value((r.getSteps() == null ? 0 : r.getSteps()) + " steps · "
                            + String.format(Locale.US, "%.2f km",
                            r.getDistanceKm() == null ? 0.0 : r.getDistanceKm()))
                    .status(null)
                    .recordedAt(r.getStartTime() == null ? null : r.getStartTime().toString())
                    .build());
        }

        // newest first, nulls last
        out.sort((a, b) -> {
            if (a.getRecordedAt() == null) return 1;
            if (b.getRecordedAt() == null) return -1;
            return b.getRecordedAt().compareTo(a.getRecordedAt());
        });
        return out;
    }

    public AdminHealthStatsResponse healthStats() {
        List<BmiRecord> bmis = bmiRecordRepository.findAll();
        List<BloodPressureRecord> bps = bpRepository.findAll();
        List<SleepRecord> sleeps = sleepRepository.findAll();
        List<WalkingSession> walks = walkingRepository.findAll();

        double avgBmi = bmis.stream()
                .filter(b -> b.getBmiValue() != null)
                .mapToDouble(BmiRecord::getBmiValue)
                .average().orElse(0.0);

        long under = 0, normal = 0, over = 0, obese = 0;
        for (BmiRecord b : bmis) {
            if (b.getCategory() == null) continue;
            switch (b.getCategory().name()) {
                case "UNDERWEIGHT" -> under++;
                case "NORMAL"      -> normal++;
                case "OVERWEIGHT"  -> over++;
                case "OBESE"       -> obese++;
                default -> { }
            }
        }

        long abnormalBp = bps.stream()
                .filter(b -> b.getStatus() != null && !"NORMAL".equals(b.getStatus().name()))
                .count();

        double avgSleepHours = sleeps.stream()
                .filter(s -> s.getTotalMinutes() != null)
                .mapToInt(SleepRecord::getTotalMinutes)
                .average().orElse(0.0) / 60.0;

        long totalSteps = walks.stream()
                .mapToLong(w -> w.getSteps() == null ? 0 : w.getSteps())
                .sum();

        return AdminHealthStatsResponse.builder()
                .totalBmiRecords(bmis.size())
                .totalBpRecords(bps.size())
                .totalSleepRecords(sleeps.size())
                .totalWalkingSessions(walks.size())
                .averageBmi(round1(avgBmi))
                .underweightCount(under)
                .normalCount(normal)
                .overweightCount(over)
                .obeseCount(obese)
                .abnormalBpCount(abnormalBp)
                .averageSleepHours(round1(avgSleepHours))
                .totalStepsAllUsers(totalSteps)
                .build();
    }

    // ==================== REMINDERS ====================

    public List<AdminReminderResponse> allReminders() {
        Map<Long, User> users = userMap();
        return reminderRepository.findAll().stream().map(r -> {
            User u = users.get(r.getUserId());
            String timing;
            if (r.getIntervalHours() != null && r.getIntervalHours() > 0) {
                timing = "Every " + r.getIntervalHours() + "h";
            } else if (r.getHour() != null) {
                timing = String.format(Locale.US, "%02d:%02d",
                        r.getHour(), r.getMinute() == null ? 0 : r.getMinute());
            } else {
                timing = "—";
            }
            return AdminReminderResponse.builder()
                    .id(r.getId())
                    .userId(r.getUserId())
                    .userName(u == null ? "—" : u.getFullName())
                    .userEmail(u == null ? "—" : u.getEmail())
                    .type(r.getType() == null ? "—" : r.getType().name())
                    .title(r.getTitle())
                    .enabled(r.isEnabled())
                    .timing(timing)
                    .build();
        }).collect(Collectors.toList());
    }

    public AdminReminderStatsResponse reminderStats() {
        List<Reminder> all = reminderRepository.findAll();

        long active = all.stream().filter(Reminder::isEnabled).count();

        Map<String, Long> byType = all.stream()
                .filter(r -> r.getType() != null)
                .collect(Collectors.groupingBy(r -> r.getType().name(), Collectors.counting()));

        long distinctUsers = all.stream().map(Reminder::getUserId).distinct().count();

        return AdminReminderStatsResponse.builder()
                .totalReminders(all.size())
                .activeReminders(active)
                .inactiveReminders(all.size() - active)
                .byType(byType)
                .usersWithReminders(distinctUsers)
                .build();
    }

    // ==================== ALERTS ====================

    public List<AdminAlertResponse> allAlerts() {
        Map<Long, User> users = userMap();
        return notificationRepository.findAll().stream()
                .sorted((a, b) -> Long.compare(b.getId(), a.getId()))
                .map(n -> {
                    User u = users.get(n.getUserId());
                    return AdminAlertResponse.builder()
                            .id(n.getId())
                            .userId(n.getUserId())
                            .userName(u == null ? "—" : u.getFullName())
                            .userEmail(u == null ? "—" : u.getEmail())
                            .title(n.getTitle())
                            .message(n.getMessage())
                            .type(n.getType())
                            .isRead(n.getIsRead())
                            .sentAt(n.getSentAt() == null ? null : n.getSentAt().toString())
                            .build();
                }).collect(Collectors.toList());
    }

    /** Sends an in-app notification to a group of users, plus a status-bar push. */
    public int broadcast(BroadcastRequest req) {
        String audience = req.getAudience() == null ? "ALL" : req.getAudience().toUpperCase();
        List<User> targets = resolveAudience(audience);

        if (targets.isEmpty()) {
            throw new BadRequestException("No users match that audience");
        }

        String title = req.getTitle().trim();
        String message = req.getMessage().trim();

        List<Notification> batch = targets.stream().map(u -> Notification.builder()
                .userId(u.getId())
                .title(title)
                .message(message)
                .type("INFO")
                .senderRole("ADMIN")
                .isRead(false)
                .sentAt(LocalDateTime.now())
                .build()).collect(Collectors.toList());

        notificationRepository.saveAll(batch);

        // Status-bar push to every recipient with a registered device token
        for (User u : targets) {
            pushNotificationService.sendToToken(u.getFcmToken(), title, message);
        }

        return batch.size();
    }

    private List<User> resolveAudience(String audience) {
        List<User> active = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.USER)
                .filter(u -> u.getStatus() != AccountStatus.BLOCKED)
                .collect(Collectors.toList());

        switch (audience) {
            case "HIGH_BMI": {
                Set<Long> ids = bmiRecordRepository.findAll().stream()
                        .filter(b -> b.getBmiValue() != null && b.getBmiValue() >= 25)
                        .map(BmiRecord::getUserId)
                        .collect(Collectors.toSet());
                return active.stream().filter(u -> ids.contains(u.getId())).collect(Collectors.toList());
            }
            case "ABNORMAL_BP": {
                Set<Long> ids = bpRepository.findAll().stream()
                        .filter(b -> b.getStatus() != null && !"NORMAL".equals(b.getStatus().name()))
                        .map(BloodPressureRecord::getUserId)
                        .collect(Collectors.toSet());
                return active.stream().filter(u -> ids.contains(u.getId())).collect(Collectors.toList());
            }
            case "INACTIVE": {
                Set<Long> walkers = walkingRepository.findAll().stream()
                        .map(WalkingSession::getUserId)
                        .collect(Collectors.toSet());
                return active.stream().filter(u -> !walkers.contains(u.getId())).collect(Collectors.toList());
            }
            default:
                return active;
        }
    }

    // ==================== SYSTEM OVERVIEW ====================

    public Map<String, Object> systemOverview() {
        Map<String, Object> counts = new LinkedHashMap<>();
        counts.put("users", userRepository.count());
        counts.put("healthProfiles", healthProfileRepository.count());
        counts.put("bmiRecords", bmiRecordRepository.count());
        counts.put("bloodPressureRecords", bpRepository.count());
        counts.put("sleepRecords", sleepRepository.count());
        counts.put("walkingSessions", walkingRepository.count());
        counts.put("reminders", reminderRepository.count());
        counts.put("notifications", notificationRepository.count());

        long admins = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN).count();
        long blocked = userRepository.findAll().stream()
                .filter(u -> u.getStatus() == AccountStatus.BLOCKED).count();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("tableCounts", counts);
        out.put("adminAccounts", admins);
        out.put("blockedAccounts", blocked);
        return out;
    }

    private double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}