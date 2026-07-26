package com.standupsync.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendInviteEmail(String toEmail, String teamName, String joinUrl) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("You've been invited to join " + teamName + " on StandupSync");
            message.setText(
                    "Hi,\n\n" +
                    "You've been invited to join \"" + teamName + "\" on StandupSync.\n\n" +
                    "Click the link below to accept (expires in 7 days):\n" + joinUrl + "\n\n" +
                    "If you weren't expecting this, you can safely ignore this email."
            );
            mailSender.send(message);
        } catch (Exception e) {
            // Don't fail the whole invite flow just because SMTP isn't configured yet in dev.
            log.warn("Failed to send invite email to {}: {}", toEmail, e.getMessage());
        }
    }

    public void sendDigestEmail(String toEmail, String teamName, String digestText) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Daily standup digest — " + teamName);
            message.setText(digestText);
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Failed to send digest email to {}: {}", toEmail, e.getMessage());
        }
    }
}
