package com.bodynex.service;

import com.bodynex.dto.request.AlertRequest;
import com.bodynex.dto.request.InviteRequest;
import com.bodynex.dto.response.*;
import com.bodynex.entity.*;
import com.bodynex.entity.enums.FamilyStatus;
import com.bodynex.exception.BadRequestException;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FamilyService {

    /** Only these relations are accepted — keeps the family module to real family members. */
    private static final Set<String> ALLOWED_RELATIONS = Set.of(
            "Father", "Mother", "Husband", "Wife", "Son", "Daughter",
            "Brother", "Sister", "Grandfather", "Grandmother",
            "Grandson", "Granddaughter", "Uncle", "Aunt",
            "Nephew", "Niece", "Cousin",
            "Father-in-law", "Mother-in-law", "Brother-in-law", "Sister-in-law",
            "Other"
    );

    private final UserRepository userRepository;
    private final FamilyMemberRepository familyRepo;
    private final NotificationRepository notificationRepo;
    private final HealthProfileRepository healthProfileRepository;
    private final BmiRecordRepository bmiRecordRepository;
    private final DailyTrackingRepository dailyTrackingRepository;
    private final SleepRecordRepository sleepRecordRepository;
    private final BloodPressureRecordRepository bpRepository;

    private User user(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /** Trims and validates the relation against the allowed list. */
    private String validateRelation(String raw) {
        String relation = raw == null ? "" : raw.trim();
        if (relation.isEmpty() || !ALLOWED_RELATIONS.contains(relation)) {
            throw new BadRequestException("Please select a valid family relation");
        }
        return relation;
    }

    // ---------- INVITE ----------
    public FamilyMemberResponse invite(String headEmail, InviteRequest req) {
        User head = user(headEmail);
        String inviteEmail = req.getEmail() == null ? "" : req.getEmail().trim().toLowerCase();

        if (inviteEmail.isEmpty()) {
            throw new BadRequestException("Email is required");
        }
        if (inviteEmail.equalsIgnoreCase(headEmail)) {
            throw new BadRequestException("You cannot invite yourself");
        }

        String relation = validateRelation(req.getRelation());

        Optional<FamilyMember> existing =
                familyRepo.findByHeadUserIdAndMemberEmail(head.getId(), inviteEmail);

        if (existing.isPresent()) {
            FamilyMember fm = existing.get();
            if (fm.getStatus() == FamilyStatus.ACCEPTED) {
                throw new BadRequestException("This person is already in your family");
            }
            if (fm.getStatus() == FamilyStatus.PENDING) {
                throw new BadRequestException("An invitation is already pending for this person");
            }
            // DECLINED -> allow re-inviting: reset the same row back to PENDING
            Optional<User> invitedAgain = userRepository.findByEmail(inviteEmail);
            fm.setStatus(FamilyStatus.PENDING);
            fm.setRelation(relation);
            fm.setMemberUserId(invitedAgain.map(User::getId).orElse(null));
            FamilyMember saved = familyRepo.save(fm);
            invitedAgain.ifPresent(u -> notify(u.getId(), "Family Invitation",
                    head.getFullName() + " invited you to join their family on BODYNEX.", "INVITE"));
            return toMemberResponse(saved, invitedAgain.orElse(null));
        }

        // New invitation
        Optional<User> invitedUser = userRepository.findByEmail(inviteEmail);

        FamilyMember fm = FamilyMember.builder()
                .headUserId(head.getId())
                .memberEmail(inviteEmail)
                .memberUserId(invitedUser.map(User::getId).orElse(null))
                .relation(relation)
                .status(FamilyStatus.PENDING)
                .build();
        fm = familyRepo.save(fm);

        invitedUser.ifPresent(u -> notify(u.getId(), "Family Invitation",
                head.getFullName() + " invited you to join their family on BODYNEX.", "INVITE"));

        return toMemberResponse(fm, invitedUser.orElse(null));
    }

    // ---------- HEAD: list my family ----------
    public FamilyOverviewResponse myFamily(String headEmail) {
        User head = user(headEmail);
        List<FamilyMember> links = familyRepo.findByHeadUserIdOrderByIdDesc(head.getId());

        List<FamilyMemberResponse> members = new ArrayList<>();
        int healthy = 0, attention = 0, scoreSum = 0, scored = 0;

        for (FamilyMember fm : links) {
            User memberUser = fm.getMemberUserId() == null ? null :
                    userRepository.findById(fm.getMemberUserId()).orElse(null);
            FamilyMemberResponse r = toMemberResponse(fm, memberUser);
            members.add(r);

            if ("ACCEPTED".equals(r.getStatus()) && r.getHealthScore() != null) {
                scoreSum += r.getHealthScore();
                scored++;
                if ("Healthy".equals(r.getHealthStatus())) healthy++;
                else attention++;
            }
        }

        int familyScore = scored == 0 ? 0 : Math.round((float) scoreSum / scored);
        String summary = familyScore >= 80 ? "Great job! Your family is staying healthy."
                : familyScore >= 60 ? "Your family is doing okay. A few members need attention."
                : scored == 0 ? "Invite your family members to start monitoring together."
                : "Some family members need attention. Check on them.";

        return FamilyOverviewResponse.builder()
                .totalMembers(links.size())
                .healthyCount(healthy)
                .attentionCount(attention)
                .familyScore(familyScore)
                .summary(summary)
                .members(members)
                .build();
    }

    // ---------- INVITEE: my pending invitations ----------
    public List<FamilyMemberResponse> myInvitations(String email) {
        User me = user(email);
        List<FamilyMember> pendings = new ArrayList<>();
        pendings.addAll(familyRepo.findByMemberUserIdAndStatus(me.getId(), FamilyStatus.PENDING));
        pendings.addAll(familyRepo.findByMemberEmailAndStatus(email.toLowerCase(), FamilyStatus.PENDING)
                .stream().filter(f -> f.getMemberUserId() == null).collect(Collectors.toList()));

        List<FamilyMemberResponse> out = new ArrayList<>();
        for (FamilyMember fm : pendings) {
            User head = userRepository.findById(fm.getHeadUserId()).orElse(null);
            out.add(FamilyMemberResponse.builder()
                    .id(fm.getId())
                    .email(fm.getMemberEmail())
                    .relation(fm.getRelation())
                    .status(fm.getStatus().name())
                    .fullName(head == null ? "Someone" : head.getFullName())
                    .registered(true)
                    .build());
        }
        return out;
    }

    // ---------- INVITEE: accept ----------
    public void accept(String email, Long linkId) {
        User me = user(email);
        FamilyMember fm = resolveInviteeLink(me, email, linkId);
        fm.setStatus(FamilyStatus.ACCEPTED);
        fm.setMemberUserId(me.getId());
        familyRepo.save(fm);

        User head = userRepository.findById(fm.getHeadUserId()).orElse(null);
        if (head != null) {
            notify(head.getId(), "Invitation Accepted",
                    me.getFullName() + " accepted your family invitation.", "INFO");
        }
    }

    // ---------- INVITEE: decline ----------
    public void decline(String email, Long linkId) {
        User me = user(email);
        FamilyMember fm = resolveInviteeLink(me, email, linkId);
        fm.setStatus(FamilyStatus.DECLINED);
        fm.setMemberUserId(me.getId());
        familyRepo.save(fm);
    }

    private FamilyMember resolveInviteeLink(User me, String email, Long linkId) {
        FamilyMember fm = familyRepo.findById(linkId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
        boolean mine = (fm.getMemberUserId() != null && fm.getMemberUserId().equals(me.getId()))
                || fm.getMemberEmail().equalsIgnoreCase(email);
        if (!mine) throw new BadRequestException("This invitation is not yours");
        return fm;
    }

    // ---------- HEAD: view accepted member's health ----------
    public MemberHealthResponse memberHealth(String headEmail, Long linkId) {
        User head = user(headEmail);
        FamilyMember fm = familyRepo.findByIdAndHeadUserId(linkId, head.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Family member not found"));
        if (fm.getStatus() != FamilyStatus.ACCEPTED || fm.getMemberUserId() == null) {
            throw new BadRequestException("This member has not accepted yet");
        }
        Long uid = fm.getMemberUserId();
        User member = userRepository.findById(uid)
                .orElseThrow(() -> new ResourceNotFoundException("Member user not found"));

        Optional<HealthProfile> profile = healthProfileRepository.findByUserId(uid);

        // BMI history: repository returns newest-first, so loop backwards for oldest -> newest
        List<BmiRecord> bmis = bmiRecordRepository.findByUserIdOrderByRecordDateDescIdDesc(uid);
        List<Double> weightHistory = new ArrayList<>();
        List<Double> bmiHistory = new ArrayList<>();
        for (int i = bmis.size() - 1; i >= 0; i--) {
            weightHistory.add(bmis.get(i).getWeightKg());
            bmiHistory.add(round1(bmis.get(i).getBmiValue()));
        }

        Double bmiValue = bmis.isEmpty() ? null : bmis.get(0).getBmiValue();
        String bmiCat = bmis.isEmpty() ? null : bmis.get(0).getCategory().name();
        Double weight = bmis.isEmpty() ? profile.map(HealthProfile::getWeightKg).orElse(null)
                : bmis.get(0).getWeightKg();
        Double height = profile.map(HealthProfile::getHeightCm).orElse(null);

        Optional<DailyTracking> daily = dailyTrackingRepository.findByUserIdAndTrackDate(uid, LocalDate.now());
        Double water = daily.map(DailyTracking::getWaterIntakeL).orElse(0.0);
        Double waterGoal = daily.map(DailyTracking::getWaterGoalL).orElse(3.0);

        Optional<SleepRecord> sleep = sleepRecordRepository.findTopByUserIdOrderByIdDesc(uid);
        Optional<BloodPressureRecord> bp = bpRepository.findTopByUserIdOrderByRecordedAtDescIdDesc(uid);

        int score = healthScore(bmiValue, bp.map(x -> x.getStatus().name()).orElse(null),
                sleep.map(SleepRecord::getSleepScore).orElse(null));

        return MemberHealthResponse.builder()
                .fullName(member.getFullName())
                .profileImage(member.getProfileImage())
                .age(profile.map(HealthProfile::getAge).orElse(null))
                .gender(profile.map(p -> p.getGender() == null ? null : p.getGender().name()).orElse(null))
                .bloodGroup(profile.map(HealthProfile::getBloodGroup).orElse(null))
                .healthScore(score)
                .healthStatus(score >= 70 ? "Healthy" : "Needs Attention")
                .bmiValue(bmiValue == null ? null : round1(bmiValue))
                .bmiCategory(bmiCat)
                .weightKg(weight)
                .heightCm(height)
                .waterIntakeL(round1(water))
                .waterGoalL(round1(waterGoal))
                .sleepMinutes(sleep.map(SleepRecord::getTotalMinutes).orElse(null))
                .sleepQuality(sleep.map(s -> s.getQuality().name()).orElse(null))
                .bloodPressureSystolic(bp.map(BloodPressureRecord::getSystolic).orElse(null))
                .bloodPressureDiastolic(bp.map(BloodPressureRecord::getDiastolic).orElse(null))
                .bloodPressureStatus(bp.map(x -> x.getStatus().name()).orElse(null))
                .weightHistory(weightHistory)
                .bmiHistory(bmiHistory)
                .build();
    }

    // ---------- HEAD: send alert ----------
    public void sendAlert(String headEmail, AlertRequest req) {
        User head = user(headEmail);
        FamilyMember fm = familyRepo.findByIdAndHeadUserId(req.getFamilyMemberId(), head.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Family member not found"));
        if (fm.getStatus() != FamilyStatus.ACCEPTED || fm.getMemberUserId() == null) {
            throw new BadRequestException("Member has not accepted yet");
        }
        String msg = (req.getMessage() == null || req.getMessage().isBlank())
                ? head.getFullName() + " is concerned about your health. Please check your vitals."
                : req.getMessage();
        notify(fm.getMemberUserId(), "Health Alert from " + head.getFullName(), msg, "ALERT");
    }

    // ---------- HEAD: remove member / cancel invitation ----------
    public void removeMember(String headEmail, Long linkId) {
        User head = user(headEmail);
        FamilyMember fm = familyRepo.findByIdAndHeadUserId(linkId, head.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Family member not found"));
        familyRepo.delete(fm);
    }

    // ---------- Notifications ----------
    // Only family invitations, invitation-accepted, and health alerts are shown.
    // Admin broadcasts and other INFO notifications are filtered out here.
    public List<NotificationResponse> myNotifications(String email) {
        User me = user(email);
        return notificationRepo.findByUserIdOrderByIdDesc(me.getId()).stream()
                .filter(n -> {
                    String type = n.getType() == null ? "" : n.getType();
                    // Family invite, health alert
                    if (type.equals("INVITE") || type.equals("ALERT")) return true;
                    // Invitation-accepted notifications (INFO from a USER, title starts with "Invitation Accepted")
                    if (type.equals("INFO") && "USER".equals(n.getSenderRole())
                            && n.getTitle() != null && n.getTitle().startsWith("Invitation Accepted")) return true;
                    // everything else (admin broadcasts, misc INFO) is hidden here
                    return false;
                })
                .map(n -> NotificationResponse.builder()
                        .id(n.getId())
                        .title(n.getTitle())
                        .message(n.getMessage())
                        .type(n.getType())
                        .isRead(n.getIsRead())
                        .sentAt(n.getSentAt() == null ? null : n.getSentAt().toString())
                        .build())
                .collect(Collectors.toList());
    }

    private void notify(Long userId, String title, String message, String type) {
        Notification n = Notification.builder()
                .userId(userId)
                .title(title)
                .message(message)
                .type(type)
                .senderRole("USER")
                .isRead(false)
                .sentAt(LocalDateTime.now())
                .build();
        notificationRepo.save(n);
    }

    // ---------- helpers ----------
    private FamilyMemberResponse toMemberResponse(FamilyMember fm, User memberUser) {
        FamilyMemberResponse.FamilyMemberResponseBuilder b = FamilyMemberResponse.builder()
                .id(fm.getId())
                .email(fm.getMemberEmail())
                .relation(fm.getRelation())
                .status(fm.getStatus().name())
                .registered(memberUser != null);

        if (memberUser != null) {
            b.fullName(memberUser.getFullName());
            b.profileImage(memberUser.getProfileImage());
            Optional<HealthProfile> profile = healthProfileRepository.findByUserId(memberUser.getId());
            b.age(profile.map(HealthProfile::getAge).orElse(null));
            b.gender(profile.map(p -> p.getGender() == null ? null : p.getGender().name()).orElse(null));

            if (fm.getStatus() == FamilyStatus.ACCEPTED) {
                Optional<BmiRecord> bmi = bmiRecordRepository.findTopByUserIdOrderByRecordDateDescIdDesc(memberUser.getId());
                Double bmiVal = bmi.map(BmiRecord::getBmiValue).orElse(null);
                String cat = bmi.map(x -> x.getCategory().name()).orElse(null);
                Optional<BloodPressureRecord> bp = bpRepository.findTopByUserIdOrderByRecordedAtDescIdDesc(memberUser.getId());
                Optional<SleepRecord> sleep = sleepRecordRepository.findTopByUserIdOrderByIdDesc(memberUser.getId());
                int score = healthScore(bmiVal, bp.map(x -> x.getStatus().name()).orElse(null),
                        sleep.map(SleepRecord::getSleepScore).orElse(null));
                b.bmiValue(bmiVal == null ? null : round1(bmiVal));
                b.bmiCategory(cat);
                b.healthScore(score);
                b.healthStatus(score >= 70 ? "Healthy" : "Needs Attention");
            }
        }
        return b.build();
    }

    private int healthScore(Double bmi, String bpStatus, Integer sleepScore) {
        double points = 0, max = 0;
        if (bmi != null) {
            double s;
            if (bmi < 18.5) s = 15; else if (bmi < 25) s = 25; else if (bmi < 30) s = 15; else s = 8;
            points += s; max += 25;
        }
        if (bpStatus != null) { points += "NORMAL".equals(bpStatus) ? 25 : 12; max += 25; }
        if (sleepScore != null) { points += (sleepScore / 100.0) * 25; max += 25; }
        if (max == 0) return 0;
        return (int) Math.round(points / max * 100);
    }

    private double round1(double v) { return Math.round(v * 10.0) / 10.0; }
}