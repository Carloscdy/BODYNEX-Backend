package com.bodynex.service;

import com.bodynex.dto.request.HealthProfileRequest;
import com.bodynex.dto.response.HealthProfileResponse;
import com.bodynex.entity.HealthProfile;
import com.bodynex.entity.User;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.HealthProfileRepository;
import com.bodynex.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HealthProfileService {

    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;

    public HealthProfileResponse saveOrUpdate(String email, HealthProfileRequest req) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        HealthProfile profile = healthProfileRepository.findByUserId(user.getId())
                .orElse(new HealthProfile());

        profile.setUser(user);
        profile.setHeightCm(req.getHeightCm());
        profile.setWeightKg(req.getWeightKg());
        profile.setAge(req.getAge());
        profile.setGender(req.getGender());
        profile.setBloodGroup(req.getBloodGroup());
        profile.setExistingDiseases(req.getExistingDiseases());

        return toResponse(healthProfileRepository.save(profile));
    }

    public HealthProfileResponse getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        HealthProfile profile = healthProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Health profile not set yet"));
        return toResponse(profile);
    }

    private HealthProfileResponse toResponse(HealthProfile p) {
        return HealthProfileResponse.builder()
                .id(p.getId()).heightCm(p.getHeightCm()).weightKg(p.getWeightKg())
                .age(p.getAge()).gender(p.getGender())
                .bloodGroup(p.getBloodGroup()).existingDiseases(p.getExistingDiseases())
                .build();
    }
}
