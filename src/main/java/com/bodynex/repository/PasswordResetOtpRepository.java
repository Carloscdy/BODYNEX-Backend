package com.bodynex.repository;

import com.bodynex.entity.PasswordResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {
    Optional<PasswordResetOtp> findTopByEmailOrderByIdDesc(String email);
    List<PasswordResetOtp> findByEmail(String email);
}