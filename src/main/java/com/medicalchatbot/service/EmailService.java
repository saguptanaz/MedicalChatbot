package com.medicalchatbot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtp(String toEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(toEmail);
        message.setSubject("Medical Chatbot - Password Reset OTP");

        message.setText(
                "Your OTP for resetting your Medical Chatbot password is: "
                        + otp
                        + "\n\nThis OTP is valid for 5 minutes."
                        + "\nDo not share this OTP with anyone."
        );

        mailSender.send(message);
    }
}