package com.example.backend.service.impl;

import com.example.backend.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {
    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;
    private final String verifyUrl;

    public EmailServiceImpl(
            JavaMailSender mailSender,
            @Value("${app.frontend.verify-email-url}") String verifyUrl
    ) {
        this.mailSender = mailSender;
        this.verifyUrl  = verifyUrl;
    }

    @Override
    public void sendVerificationEmail(String to, String token) {
        String link = String.format("%s?token=%s", verifyUrl, token);

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to);
        msg.setSubject("Please verify your email");
        msg.setText(
                "Hello,\n\n" +
                        "Please verify your account by clicking the link below:\n" +
                        link + "\n\n" +
                        "If you did not request this, you can safely ignore this email.\n"
        );

        try {
            mailSender.send(msg);
            logger.info("Verification email sent to {}", to);
        } catch (MailException e) {
            logger.error("Failed to send verification email to {}: {}", to, e.getMessage());
            // Optionally re-throw to roll back the transaction:
            throw e;
        }
    }
}
