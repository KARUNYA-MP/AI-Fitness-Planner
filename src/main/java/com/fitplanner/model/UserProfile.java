package com.fitplanner.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_profiles")
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false)
    private String gender;

    @Column(nullable = false)
    private Double height; // in cm

    @Column(nullable = false)
    private Double weight; // in kg

    @Column(nullable = false)
    private Double bmi;

    @Column(nullable = false)
    private String fitnessGoal; // Weight Loss, Weight Gain, Maintain Weight

    @Column(nullable = false)
    private String activityLevel; // Sedentary, Lightly Active, Moderately Active, Very Active

    @Column(length = 1000)
    private String medicalConditions;

    @Column(nullable = false)
    private String foodPreference; // Vegetarian, Non-Vegetarian, Vegan

    @Column(nullable = false)
    private Double waterIntakeGoal; // in Liters or ml

    @Column(nullable = false)
    private Double sleepHoursGoal;

    @Column(nullable = false)
    private String workoutExperience; // Beginner, Intermediate, Advanced

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        calculateBmi();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateBmi();
    }

    public void calculateBmi() {
        if (height != null && height > 0 && weight != null && weight > 0) {
            double heightInMeters = height / 100.0;
            this.bmi = weight / (heightInMeters * heightInMeters);
            this.bmi = Math.round(this.bmi * 100.0) / 100.0;
        } else {
            this.bmi = 0.0;
        }
    }

    public UserProfile() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public Double getBmi() { return bmi; }
    public void setBmi(Double bmi) { this.bmi = bmi; }

    public String getFitnessGoal() { return fitnessGoal; }
    public void setFitnessGoal(String fitnessGoal) { this.fitnessGoal = fitnessGoal; }

    public String getActivityLevel() { return activityLevel; }
    public void setActivityLevel(String activityLevel) { this.activityLevel = activityLevel; }

    public String getMedicalConditions() { return medicalConditions; }
    public void setMedicalConditions(String medicalConditions) { this.medicalConditions = medicalConditions; }

    public String getFoodPreference() { return foodPreference; }
    public void setFoodPreference(String foodPreference) { this.foodPreference = foodPreference; }

    public Double getWaterIntakeGoal() { return waterIntakeGoal; }
    public void setWaterIntakeGoal(Double waterIntakeGoal) { this.waterIntakeGoal = waterIntakeGoal; }

    public Double getSleepHoursGoal() { return sleepHoursGoal; }
    public void setSleepHoursGoal(Double sleepHoursGoal) { this.sleepHoursGoal = sleepHoursGoal; }

    public String getWorkoutExperience() { return workoutExperience; }
    public void setWorkoutExperience(String workoutExperience) { this.workoutExperience = workoutExperience; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
