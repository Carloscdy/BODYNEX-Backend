package com.bodynex.service;

import com.bodynex.dto.request.ReminderRequest;
import com.bodynex.dto.response.ReminderResponse;
import com.bodynex.entity.Reminder;
import com.bodynex.entity.User;
import com.bodynex.entity.enums.ReminderType;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.ReminderRepository;
import com.bodynex.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReminderService {

    private final UserRepository userRepository;
    private final ReminderRepository reminderRepository;

    private Long uid(String email) {
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return u.getId();
    }

    public ReminderResponse create(String email, ReminderRequest req) {
        Reminder r = Reminder.builder()
                .userId(uid(email))
                .type(req.getType())
                .enabled(req.isEnabled())
                .isActive(req.isEnabled())
                .title(titleFor(req.getType()))
                .description(subtitleFor(req))
                .intervalHours(req.getIntervalHours())
                .hour(req.getHour())
                .minute(req.getMinute())
                .daysCsv(req.getDaysCsv())
                .build();
        return toResponse(reminderRepository.save(r));
    }

    public ReminderResponse update(String email, Long id, ReminderRequest req) {
        Reminder r = reminderRepository.findByIdAndUserId(id, uid(email))
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found"));
        r.setType(req.getType());
        r.setEnabled(req.isEnabled());
        r.setIsActive(req.isEnabled());
        r.setTitle(titleFor(req.getType()));
        r.setDescription(subtitleFor(req));
        r.setIntervalHours(req.getIntervalHours());
        r.setHour(req.getHour());
        r.setMinute(req.getMinute());
        r.setDaysCsv(req.getDaysCsv());
        return toResponse(reminderRepository.save(r));
    }

    public ReminderResponse toggle(String email, Long id, boolean enabled) {
        Reminder r = reminderRepository.findByIdAndUserId(id, uid(email))
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found"));
        r.setEnabled(enabled);
        r.setIsActive(enabled);
        return toResponse(reminderRepository.save(r));
    }

    public void delete(String email, Long id) {
        Reminder r = reminderRepository.findByIdAndUserId(id, uid(email))
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found"));
        reminderRepository.delete(r);
    }

    public List<ReminderResponse> list(String email) {
        return reminderRepository.findByUserIdOrderByIdDesc(uid(email))
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private ReminderResponse toResponse(Reminder r) {
        return ReminderResponse.builder()
                .id(r.getId())
                .type(r.getType().name())
                .enabled(r.isEnabled())
                .intervalHours(r.getIntervalHours())
                .hour(r.getHour())
                .minute(r.getMinute())
                .daysCsv(r.getDaysCsv())
                .build();
    }

    // ---------- helpers ----------
    private String titleFor(ReminderType type) {
        switch (type) {
            case WATER: return "Water Reminder";
            case MEDICINE: return "Medicine Reminder";
            case WALK: return "Walk Reminder";
            case SCREEN_BREAK: return "Screen Break Reminder";
            case SLEEP: return "Sleep Reminder";
            default: return "Reminder";
        }
    }

    private String subtitleFor(ReminderRequest req) {
        boolean interval = req.getType() == ReminderType.WATER
                || req.getType() == ReminderType.SCREEN_BREAK;
        if (interval) {
            int h = req.getIntervalHours() == null ? 1 : req.getIntervalHours();
            return "Every " + h + " hour" + (h > 1 ? "s" : "");
        } else {
            int h = req.getHour() == null ? 8 : req.getHour();
            int m = req.getMinute() == null ? 0 : req.getMinute();
            return String.format("At %02d:%02d", h, m);
        }
    }
}