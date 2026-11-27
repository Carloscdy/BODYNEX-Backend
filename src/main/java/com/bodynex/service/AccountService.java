package com.bodynex.service;

import com.bodynex.dto.request.ChangePasswordRequest;
import com.bodynex.dto.request.ProfileImageRequest;
import com.bodynex.dto.request.UpdateProfileRequest;
import com.bodynex.dto.response.AccountResponse;
import com.bodynex.entity.BmiRecord;
import com.bodynex.entity.HealthProfile;
import com.bodynex.entity.User;
import com.bodynex.entity.enums.AuthProvider;
import com.bodynex.entity.enums.Gender;
import com.bodynex.exception.BadRequestException;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.BmiRecordRepository;
import com.bodynex.repository.HealthProfileRepository;
import com.bodynex.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountService {

    /** ~1.4 MB of Base64 ≈ 1 MB image. Plenty for a 400x400 avatar. */
    private static final int MAX_IMAGE_CHARS = 1_400_000;

    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final BmiRecordRepository bmiRecordRepository;
    private final PasswordEncoder passwordEncoder;

    private User user(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    // ---------- GET my account ----------
    public AccountResponse getAccount(String email) {
        return toResponse(user(email));
    }

    // ---------- UPDATE profile (name + health profile) ----------
    public AccountResponse updateProfile(String email, UpdateProfileRequest req) {
        User u = user(email);

        if (req.getFullName() != null && !req.getFullName().trim().isEmpty()) {
            u.setFullName(req.getFullName().trim());
            userRepository.save(u);
        }

        HealthProfile profile = healthProfileRepository.findByUserId(u.getId())
                .orElse(new HealthProfile());
        profile.setUser(u);

        if (req.getHeightCm() != null) profile.setHeightCm(req.getHeightCm());
        if (req.getWeightKg() != null) profile.setWeightKg(req.getWeightKg());
        if (req.getAge() != null) profile.setAge(req.getAge());
        if (req.getGender() != null && !req.getGender().isBlank()) {
            try {
                profile.setGender(Gender.valueOf(req.getGender().trim().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Invalid gender");
            }
        }
        if (req.getBloodGroup() != null) profile.setBloodGroup(req.getBloodGroup().trim());
        if (req.getExistingDiseases() != null) profile.setExistingDiseases(req.getExistingDiseases().trim());

        // height/weight/age/gender are NOT NULL in health_profiles — require them on first save
        if (profile.getId() == null &&
                (profile.getHeightCm() == null || profile.getWeightKg() == null
                        || profile.getAge() == null || profile.getGender() == null)) {
            throw new BadRequestException("Height, weight, age and gender are required");
        }

        healthProfileRepository.save(profile);
        return toResponse(u);
    }

    // ---------- PROFILE IMAGE ----------
    public AccountResponse updateImage(String email, ProfileImageRequest req) {
        User u = user(email);
        String img = req.getImage();
        if (img == null || img.trim().isEmpty()) {
            throw new BadRequestException("No image provided");
        }
        int comma = img.indexOf(",");
        if (img.startsWith("data:") && comma > 0) img = img.substring(comma + 1);
        img = img.trim();

        if (img.length() > MAX_IMAGE_CHARS) {
            throw new BadRequestException("Image is too large. Please choose a smaller photo.");
        }
        u.setProfileImage(img);
        userRepository.save(u);
        return toResponse(u);
    }

    public AccountResponse removeImage(String email) {
        User u = user(email);
        u.setProfileImage(null);
        userRepository.save(u);
        return toResponse(u);
    }

    // ---------- CHANGE PASSWORD ----------
    public void changePassword(String email, ChangePasswordRequest req) {
        User u = user(email);

        // Google accounts have no real password — theirs is managed by Google
        if (u.getAuthProvider() == AuthProvider.GOOGLE) {
            throw new BadRequestException(
                    "Your password is managed by Google and can't be changed here.");
        }

        if (!passwordEncoder.matches(req.getCurrentPassword(), u.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (passwordEncoder.matches(req.getNewPassword(), u.getPasswordHash())) {
            throw new BadRequestException("New password must be different from the current one");
        }
        u.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(u);
    }

    // ---------- helper ----------
    private AccountResponse toResponse(User u) {
        Optional<HealthProfile> p = healthProfileRepository.findByUserId(u.getId());
        Optional<BmiRecord> bmi = bmiRecordRepository.findTopByUserIdOrderByRecordDateDescIdDesc(u.getId());

        return AccountResponse.builder()
                .id(u.getId())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .profileImage(u.getProfileImage())
                .heightCm(p.map(HealthProfile::getHeightCm).orElse(null))
                .weightKg(p.map(HealthProfile::getWeightKg).orElse(null))
                .age(p.map(HealthProfile::getAge).orElse(null))
                .gender(p.map(x -> x.getGender() == null ? null : x.getGender().name()).orElse(null))
                .bloodGroup(p.map(HealthProfile::getBloodGroup).orElse(null))
                .existingDiseases(p.map(HealthProfile::getExistingDiseases).orElse(null))
                .bmiValue(bmi.map(b -> Math.round(b.getBmiValue() * 10.0) / 10.0).orElse(null))
                .bmiCategory(bmi.map(b -> b.getCategory().name()).orElse(null))
                .memberSince(u.getCreatedAt() == null ? null : u.getCreatedAt().toLocalDate().toString())
                .build();
    }
}