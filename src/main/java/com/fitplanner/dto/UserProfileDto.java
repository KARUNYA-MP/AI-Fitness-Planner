package com.fitplanner.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UserProfileDto {
    @NotBlank
    private String fullName;

    @NotNull
    @Min(1)
    @Max(120)
    private Integer age;

    @NotBlank
    private String gender;

    @NotNull
    @Min(30)
    @Max(300)
    private Double height; // in cm

    @NotNull
    @Min(5)
    @Max(500)
    private Double weight; // in kg

    @NotBlank
    private String fitnessGoal;

    @NotBlank
    private String activityLevel;

    private String medicalConditions;

    @NotBlank
    private String foodPreference;

    @NotNull
    @Min(0)
    private Double waterIntakeGoal;

    @NotNull
    @Min(0)
    private Double sleepHoursGoal;

    @NotBlank
    private String workoutExperience;

    public UserProfileDto() {}

    // Getters and Setters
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
}
