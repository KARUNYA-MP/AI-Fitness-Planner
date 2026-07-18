package com.fitplanner.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public void sendPasswordResetEmail(String toEmail, String token, String appUrl) {
        String resetUrl = appUrl + "/index.html?resetToken=" + token;
        String subject = "Password Reset Request - AI Fitness Planner";
        String content = "Hello,\n\nYou have requested to reset your password. Click the link below to set a new password:\n" 
                + resetUrl + "\n\nThis link is valid for 15 minutes.\n\nBest regards,\nAI Fitness Planner Team";

        logger.info("Sending password reset email to: {}", toEmail);
        logger.info("Reset Link: {}", resetUrl);

        if (mailEnabled && mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(toEmail);
                message.setSubject(subject);
                message.setText(content);
                mailSender.send(message);
                logger.info("Email sent successfully.");
            } catch (Exception e) {
                logger.error("Failed to send email to {}", toEmail, e);
            }
        } else {
            logger.info("[MOCK EMAIL] Email logging activated (app.mail.enabled is false).");
        }
    }

    public void sendDailyNotification(String toEmail, String username, String fitnessGoal) {
        String subject = "Daily Fitness Reminder & Tips - AI Fitness Planner";
        String content = "Hello " + username + ",\n\n"
                + "Here is your daily fitness summary to help you achieve your goal: " + fitnessGoal + "\n\n"
                + "💧 Water Intake: Keep logging your water intake to hit your daily goal!\n"
                + "🥗 Meal Reminder: Stick to your personalized meal plan. Don't skip meals!\n"
                + "🏋️ Workout Reminder: Make sure to log your workout today. Every step counts!\n"
                + "😴 Sleep: Prioritize 7-8 hours of restful sleep tonight.\n\n"
                + "💡 Daily Health Tip: Consistency is the key to progress. Small actions daily compound into life-changing results.\n\n"
                + "Have a great day!\nAI Fitness Planner Team";

        logger.info("Sending daily reminder to: {}", toEmail);

        if (mailEnabled && mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(toEmail);
                message.setSubject(subject);
                message.setText(content);
                mailSender.send(message);
                logger.info("Daily email notification sent successfully.");
            } catch (Exception e) {
                logger.error("Failed to send daily email to {}", toEmail, e);
            }
        } else {
            logger.info("[MOCK EMAIL] Daily reminder logged to console.");
        }
    }
}
