package com.fitplanner.controller;

import com.fitplanner.service.FitnessPlanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/fitness-plan")
public class FitnessPlanController {

    @Autowired
    private FitnessPlanService planService;

    @GetMapping
    public ResponseEntity<?> getFitnessPlan(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized access."));
        }

        java.util.Optional<com.fitplanner.model.FitnessPlan> planOpt = planService.getPlanByUserId(userId);
        if (planOpt.isPresent()) {
            return ResponseEntity.ok(planOpt.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Fitness plan not generated yet. Please complete health assessment first."));
        }
    }
}
