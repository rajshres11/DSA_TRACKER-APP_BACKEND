package com.dsatracker.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailDeliveryService {
    private final JavaMailSender mailSender;
    private final String from;

    public EmailDeliveryService(JavaMailSender mailSender, @Value("${spring.mail.username:}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    public void sendCode(String email, String code, String purpose) {
        if (from == null || from.isBlank()) {
            throw new IllegalStateException("Email sender is not configured. Set MAIL_USERNAME and MAIL_PASSWORD.");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject(purpose.equals("VERIFY_EMAIL") ? "Verify your A2Z Tracker email" : "Your A2Z Tracker sign-in code");
        message.setText("Your A2Z Tracker verification code is: " + code
                + "\n\nIt expires in 10 minutes. If you did not request this code, you can ignore this email.");
        mailSender.send(message);
    }
}
