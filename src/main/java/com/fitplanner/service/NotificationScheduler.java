package com.fitplanner.service;

import com.fitplanner.model.User;
import com.fitplanner.model.UserProfile;
import com.fitplanner.repository.UserProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationScheduler {

    private static final Logger logger = LoggerFactory.getLogger(NotificationScheduler.class);

    @Autowired
    private UserProfileRepository profileRepository;

    @Autowired
    private NotificationService notificationService;

    // Daily fitness advice and logs checking at 8:00 AM daily
    @Scheduled(cron = "0 0 8 * * ?")
    public void sendDailyReminders() {
        logger.info("Starting scheduled daily fitness notification dispatch...");
        List<UserProfile> profiles = profileRepository.findAll();
        for (UserProfile profile : profiles) {
            User user = profile.getUser();
            if (user != null && user.getEmail() != null) {
                notificationService.sendDailyNotification(user.getEmail(), profile.getFullName(), profile.getFitnessGoal());
            }
        }
        logger.info("Scheduled notification dispatch complete. Total sent: {}", profiles.size());
    }
}
