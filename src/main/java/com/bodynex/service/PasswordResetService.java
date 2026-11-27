package com.bodynex.service;

import com.bodynex.dto.request.ForgotPasswordRequest;
import com.bodynex.dto.request.ResetPasswordRequest;
import com.bodynex.dto.request.VerifyOtpRequest;
import com.bodynex.entity.PasswordResetOtp;
import com.bodynex.entity.User;
import com.bodynex.entity.enums.AuthProvider;
import com.bodynex.exception.BadRequestException;
import com.bodynex.repository.PasswordResetOtpRepository;
import com.bodynex.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final int MAX_ATTEMPTS = 5;
    private final SecureRandom random = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${bodynex.otp.expiry-minutes:10}")
    private int expiryMinutes;

    /** Always returns quietly so the endpoint can't be used to discover which emails exist. */
    @Transactional
    public void requestReset(ForgotPasswordRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        Optional<User> maybeUser = userRepository.findByEmail(email);

        if (maybeUser.isEmpty()) return;

        User user = maybeUser.get();
        if (user.getAuthProvider() == AuthProvider.GOOGLE) {
            throw new BadRequestException(
                    "This account uses Google Sign-In. Please continue with Google instead.");
        }

        otpRepository.deleteAll(otpRepository.findByEmail(email));

        String code = String.format("%06d", random.nextInt(1_000_000));
        PasswordResetOtp otp = PasswordResetOtp.builder()
                .email(email)
                .otpCode(code)
                .expiresAt(LocalDateTime.now().plusMinutes(expiryMinutes))
                .used(false)
                .attempts(0)
                .build();
        otpRepository.save(otp);

        emailService.sendOtp(email, user.getFullName(), code, expiryMinutes);
    }

    public void verifyOtp(VerifyOtpRequest req) {
        validateOtp(req.getEmail().trim().toLowerCase(), req.getOtp().trim());
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        PasswordResetOtp otp = validateOtp(email, req.getOtp().trim());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Account not found"));

        user.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);

        otp.setUsed(true);
        otpRepository.save(otp);
    }

    private PasswordResetOtp validateOtp(String email, String code) {
        PasswordResetOtp otp = otpRepository.findTopByEmailOrderByIdDesc(email)
                .orElseThrow(() -> new BadRequestException("No reset code found. Please request a new one."));

        if (Boolean.TRUE.equals(otp.getUsed()))
            throw new BadRequestException("This code has already been used. Please request a new one.");

        if (otp.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new BadRequestException("This code has expired. Please request a new one.");

        int attempts = otp.getAttempts() == null ? 0 : otp.getAttempts();
        if (attempts >= MAX_ATTEMPTS)
            throw new BadRequestException("Too many incorrect attempts. Please request a new code.");

        if (!otp.getOtpCode().equals(code)) {
            otp.setAttempts(attempts + 1);
            otpRepository.save(otp);
            throw new BadRequestException("Incorrect code. Please check and try again.");
        }
        return otp;
    }
}