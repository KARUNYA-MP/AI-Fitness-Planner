package com.fitplanner.dto;

import java.time.LocalDate;

public class LogEntryDto {
    private LocalDate logDate;
    private Double currentWeight;
    private Double waterIntake;
    private Integer caloriesConsumed;
    private Integer caloriesBurned;
    private Boolean workoutCompleted;
    private Double sleepHours;
    private String bodyMeasurementsJson;

    public LogEntryDto() {}

    // Getters and Setters
    public LocalDate getLogDate() { return logDate; }
    public void setLogDate(LocalDate logDate) { this.logDate = logDate; }

    public Double getCurrentWeight() { return currentWeight; }
    public void setCurrentWeight(Double currentWeight) { this.currentWeight = currentWeight; }

    public Double getWaterIntake() { return waterIntake; }
    public void setWaterIntake(Double waterIntake) { this.waterIntake = waterIntake; }

    public Integer getCaloriesConsumed() { return caloriesConsumed; }
    public void setCaloriesConsumed(Integer caloriesConsumed) { this.caloriesConsumed = caloriesConsumed; }

    public Integer getCaloriesBurned() { return caloriesBurned; }
    public void setCaloriesBurned(Integer caloriesBurned) { this.caloriesBurned = caloriesBurned; }

    public Boolean getWorkoutCompleted() { return workoutCompleted; }
    public void setWorkoutCompleted(Boolean workoutCompleted) { this.workoutCompleted = workoutCompleted; }

    public Double getSleepHours() { return sleepHours; }
    public void setSleepHours(Double sleepHours) { this.sleepHours = sleepHours; }

    public String getBodyMeasurementsJson() { return bodyMeasurementsJson; }
    public void setBodyMeasurementsJson(String bodyMeasurementsJson) { this.bodyMeasurementsJson = bodyMeasurementsJson; }
}
