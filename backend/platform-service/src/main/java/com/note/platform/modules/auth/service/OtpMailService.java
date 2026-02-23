package com.note.platform.modules.auth.service;

import com.note.platform.modules.auth.security.OtpProperties;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OtpMailService {

    private final JavaMailSender mailSender;
    private final OtpProperties otpProperties;

    public OtpMailService(JavaMailSender mailSender, OtpProperties otpProperties) {
        this.mailSender = mailSender;
        this.otpProperties = otpProperties;
    }

    public void sendOtp(String toEmail, String code, long expiresInSeconds) {
        if (otpProperties.getMailFrom() == null || otpProperties.getMailFrom().isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "OTP mail sender is not configured");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(otpProperties.getMailFrom());
        message.setTo(toEmail);
        message.setSubject(otpProperties.getSubject());
        message.setText("""
                Your verification code is: %s

                This code expires in %d seconds.
                If this operation was not initiated by you, please ignore this email.
                """.formatted(code, expiresInSeconds));

        try {
            mailSender.send(message);
        } catch (MailException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Failed to send OTP email");
        }
    }
}
