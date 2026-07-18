package com.fitplanner.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "fitness_plans")
public class FitnessPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @Column(nullable = false)
    private Integer caloriesTarget;

    @Column(columnDefinition = "TEXT")
    private String dietPlanJson;

    @Column(columnDefinition = "TEXT")
    private String workoutPlanJson;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public FitnessPlan() {}

    public FitnessPlan(User user, Integer caloriesTarget, String dietPlanJson, String workoutPlanJson) {
        this.user = user;
        this.caloriesTarget = caloriesTarget;
        this.dietPlanJson = dietPlanJson;
        this.workoutPlanJson = workoutPlanJson;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Integer getCaloriesTarget() { return caloriesTarget; }
    public void setCaloriesTarget(Integer caloriesTarget) { this.caloriesTarget = caloriesTarget; }

    public String getDietPlanJson() { return dietPlanJson; }
    public void setDietPlanJson(String dietPlanJson) { this.dietPlanJson = dietPlanJson; }

    public String getWorkoutPlanJson() { return workoutPlanJson; }
    public void setWorkoutPlanJson(String workoutPlanJson) { this.workoutPlanJson = workoutPlanJson; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
