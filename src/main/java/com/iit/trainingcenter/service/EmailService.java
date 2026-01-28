package com.iit.trainingcenter.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.mode:MOCK}")
    private String mailMode;

    @Value("${app.mail.sender:no-reply@trainingcenter.com}")
    private String fromEmail;

    private void sendEmail(String to, String subject, String body) {
        if ("MOCK".equalsIgnoreCase(mailMode)) {
            log.info("📧 [MOCK EMAIL] To: {} | Subject: {}", to, subject);
            log.info("Body: {}", body);
            log.info("--------------------------------------------------");
        } else {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromEmail);
                message.setTo(to);
                message.setSubject(subject);
                message.setText(body);
                mailSender.send(message);
                log.info("🚀 [REAL EMAIL] Successfully sent to: {}", to);
            } catch (Exception e) {
                log.error("❌ Failed to send REAL email to {}: {}", to, e.getMessage());
                // Fallback to logging even in real mode if it fails
                log.info("Fallback Mock Log: To: {} | Subject: {} | Body: {}", to, subject, body);
            }
        }
    }

    public void sendRegistrationWelcome(String toEmail, String studentName) {
        String subject = "Welcome to Training Center!";
        String body = String.format("Dear %s,\n\nWelcome aboard! Your account has been successfully created.\n" +
                "You can now log in and explore our available courses.", studentName);
        sendEmail(toEmail, subject, body);
    }

    public void sendEnrollmentConfirmation(String toEmail, String studentName, String courseTitle) {
        String subject = "Enrollment Confirmed - " + courseTitle;
        String body = String.format("Dear %s,\n\nYou have successfully enrolled in: %s.", studentName, courseTitle);
        sendEmail(toEmail, subject, body);
    }

    public void sendUnenrollmentNotification(String toEmail, String studentName, String courseTitle) {
        String subject = "Unenrollment - " + courseTitle;
        String body = String.format("Dear %s,\n\nYou have been withdrawn from the course: %s.", studentName,
                courseTitle);
        sendEmail(toEmail, subject, body);
    }

    public void sendTrainerEnrollmentNotification(String trainerEmail, String trainerName, String studentName,
            String courseName, LocalDate enrollmentDate) {
        String subject = "New Student Enrollment - " + courseName;
        String body = String.format("Dear %s,\n\n%s has enrolled in your course '%s' on %s.",
                trainerName, studentName, courseName, enrollmentDate);
        sendEmail(trainerEmail, subject, body);
    }

    public void sendTrainerWithdrawalNotification(String trainerEmail, String trainerName, String studentName,
            String courseName, LocalDate withdrawalDate) {
        String subject = "Student Withdrawal - " + courseName;
        String body = String.format("Dear %s,\n\n%s has withdrawn from your course '%s' on %s.",
                trainerName, studentName, courseName, withdrawalDate);
        sendEmail(trainerEmail, subject, body);
    }

    public void sendGradeNotification(String studentEmail, String studentName, String courseName, Double grade) {
        String subject = "Grade Posted - " + courseName;
        String body = String.format("Dear %s,\n\nYour grade for %s has been posted: %s/20.",
                studentName, courseName, grade);
        sendEmail(studentEmail, subject, body);
    }
}
