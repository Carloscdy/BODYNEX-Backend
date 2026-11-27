package com.bodynex.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${bodynex.mail.from}")
    private String from;

    @Async
    public void sendOtp(String to, String name, String otp, int minutes) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(to);
        msg.setSubject("BODYNEX Password Reset Code");
        msg.setText("Hello " + (name == null ? "" : name) + ",\n\n"
                + "Your BODYNEX password reset code is:\n\n"
                + "        " + otp + "\n\n"
                + "This code expires in " + minutes + " minutes.\n"
                + "If you didn't request a password reset, you can safely ignore this email.\n\n"
                + "— BODYNEX Team");
        mailSender.send(msg);
    }
}