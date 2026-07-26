package com.appointment.api.service;

import com.appointment.api.model.Appointment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;

    public void sendBookingConfirmation(String toEmail, Appointment appointment) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Appointment Confirmed");
            message.setText("Your appointment with Dr. " + appointment.getDoctor().getName() +
                    " on " + appointment.getSlot().getDate() +
                    " at " + appointment.getSlot().getStartTime() + " is confirmed.");
            mailSender.send(message);
        } catch (Exception e) {
            // Don't let email failure break the booking itself
            log.warn("Failed to send booking confirmation email: {}", e.getMessage());
        }
    }

    public void sendCancellationNotice(String toEmail, Appointment appointment) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Appointment Cancelled");
            message.setText("Your appointment with Dr. " + appointment.getDoctor().getName() +
                    " on " + appointment.getSlot().getDate() + " has been cancelled.");
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Failed to send cancellation email: {}", e.getMessage());
        }
    }
}
