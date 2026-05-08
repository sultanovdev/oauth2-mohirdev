package com.example.oauth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendLoginNotification(String toEmail, String userName) {
        if (!StringUtils.hasText(toEmail) || !StringUtils.hasText(userName)) {
            log.warn("Skipping login notification because email or user name is missing");
            return;
        }

        try {
            SimpleMailMessage message = buildLoginNotificationMessage(toEmail, userName);
            mailSender.send(message);
            log.info("Login notification email sent to {}", toEmail);
        } catch (Exception exception) {
            log.error("Failed to send login notification email to {}", toEmail, exception);
        }
    }

    private SimpleMailMessage buildLoginNotificationMessage(String toEmail, String userName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Tizimga kirish xabarnomasi");
        message.setText("Ushbu akkount " + userName + " tizimdan avtorizatsiyadan o'tdi");
        return message;
    }
}
