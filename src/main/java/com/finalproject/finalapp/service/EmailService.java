package com.finalproject.finalapp.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Сервис для отправки email-сообщений, в частности, для подтверждения регистрации.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    /**
     * Отправляет письмо с 6-значным кодом для подтверждения email.
     * * @param toEmail Email-адрес получателя.
     * @param firstName Имя получателя (для персонализации).
     * @param verificationCode 6-значный код подтверждения.
     */
    public void sendVerificationEmail(String toEmail, String firstName, String verificationCode) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            // Обновлено с Spotify на FinalApp
            message.setSubject("Verify Your FinalApp Account");
            message.setText(String.format(
                    "Hello %s,\n\n" +
                            "Your verification code is: %s\n\n" +
                            "This code will expire in 15 minutes.\n\n" +
                            "If you didn't create this account, please ignore this email.\n\n" +
                            "Best regards,\n" +
                            "FinalApp Team", // Обновлено с Spotify на FinalApp
                    firstName != null && !firstName.isEmpty() ? firstName : "User",
                    verificationCode
            ));

            mailSender.send(message);
            log.info("Verification email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send email to: {}", toEmail, e);
            // Бросаем RuntimeException, чтобы обработчик ошибок мог вернуть HTTP 500
            throw new RuntimeException("Failed to send verification email");
        }
    }
}