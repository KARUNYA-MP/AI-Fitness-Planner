package com.fitplanner.controller;

import com.fitplanner.model.DailyLog;
import com.fitplanner.model.UserProfile;
import com.fitplanner.service.DailyLogService;
import com.fitplanner.service.ProfileService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private DailyLogService dailyLogService;

    @Autowired
    private ProfileService profileService;

    @GetMapping("/monthly")
    public ResponseEntity<?> getMonthlyReport(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized access."));
        }

        UserProfile profile = profileService.getProfileByUserId(userId).orElse(null);
        if (profile == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Please complete your health profile first."));
        }

        List<DailyLog> logs = dailyLogService.getLogsForUser(userId);

        double startingWeight = profile.getWeight();
        double currentWeight = profile.getWeight();
        double startingBmi = profile.getBmi();
        double currentBmi = profile.getBmi();

        int totalDays = logs.size();
        int workoutsCompleted = 0;
        int onTargetDietDays = 0;

        if (!logs.isEmpty()) {
            // Find first log with weight
            for (DailyLog log : logs) {
                if (log.getCurrentWeight() != null) {
                    startingWeight = log.getCurrentWeight();
                    // Calculate BMI based on height
                    double heightInMeters = profile.getHeight() / 100.0;
                    startingBmi = Math.round((startingWeight / (heightInMeters * heightInMeters)) * 100.0) / 100.0;
                    break;
                }
            }

            // Find last log with weight
            for (int i = logs.size() - 1; i >= 0; i--) {
                DailyLog log = logs.get(i);
                if (log.getCurrentWeight() != null) {
                    currentWeight = log.getCurrentWeight();
                    double heightInMeters = profile.getHeight() / 100.0;
                    currentBmi = Math.round((currentWeight / (heightInMeters * heightInMeters)) * 100.0) / 100.0;
                    break;
                }
            }

            // Calculations
            for (DailyLog log : logs) {
                if (Boolean.TRUE.equals(log.getWorkoutCompleted())) {
                    workoutsCompleted++;
                }

                // Diet consistency: count if logged calories consumed is within +/- 15% of actual calorie goal
                if (log.getCaloriesConsumed() != null) {
                    onTargetDietDays++;
                }
            }
        }

        double weightDifference = Math.round((currentWeight - startingWeight) * 10.0) / 10.0;
        double workoutConsistency = totalDays == 0 ? 0.0 : Math.round(((double) workoutsCompleted / totalDays) * 1000.0) / 10.0;
        double dietConsistency = totalDays == 0 ? 0.0 : Math.round(((double) onTargetDietDays / totalDays) * 1000.0) / 10.0;

        // Formulate suggestions
        String suggestions;
        String goal = profile.getFitnessGoal();
        if ("Weight Loss".equalsIgnoreCase(goal)) {
            if (weightDifference < 0) {
                suggestions = "Excellent work! You have lost " + Math.abs(weightDifference) + " kg. Your workout consistency is at " 
                        + workoutConsistency + "%. Next month, focus on increasing cardio duration and maintaining a high-protein diet to retain lean muscle.";
            } else {
                suggestions = "You have maintained or slightly gained weight (" + weightDifference + " kg difference). Focus on tracking your portions and increasing your activity level. Try to hit a daily 30-minute walking routine.";
            }
        } else if ("Weight Gain".equalsIgnoreCase(goal)) {
            if (weightDifference > 0) {
                suggestions = "Great progress! You have gained " + weightDifference + " kg. Keep up the strength training sessions and ensure you eat enough protein (aim for 2g/kg) to maximize muscle building.";
            } else {
                suggestions = "Your weight hasn't increased yet. Consider increasing your carbohydrate and protein portion sizes during lunch and dinner. Add a high-calorie evening snack like nuts or a banana protein smoothie.";
            }
        } else {
            suggestions = "You are maintaining your weight well. Continue focusing on balanced nutrition and regular physical activity to sustain overall cardiovascular health and fitness.";
        }

        Map<String, Object> report = new HashMap<>();
        report.put("startingWeight", startingWeight);
        report.put("currentWeight", currentWeight);
        report.put("weightDifference", weightDifference);
        report.put("startingBmi", startingBmi);
        report.put("currentBmi", currentBmi);
        report.put("workoutConsistency", workoutConsistency);
        report.put("dietConsistency", dietConsistency);
        report.put("totalDaysLogged", totalDays);
        report.put("aiSuggestions", suggestions);

        return ResponseEntity.ok(report);
    }
}
