package com.fitplanner.service;

import com.fitplanner.dto.UserProfileDto;
import com.fitplanner.model.FitnessPlan;
import com.fitplanner.model.User;
import com.fitplanner.model.UserProfile;
import com.fitplanner.repository.FitnessPlanRepository;
import com.fitplanner.repository.UserProfileRepository;
import com.fitplanner.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProfileService {

    @Autowired
    private UserProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FitnessPlanRepository fitnessPlanRepository;

    @Autowired
    private AIService aiService;

    public Optional<UserProfile> getProfileByUserId(Long userId) {
        return profileRepository.findByUserId(userId);
    }

    @Transactional
    public UserProfile saveProfile(Long userId, UserProfileDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        UserProfile profile = profileRepository.findByUserId(userId).orElse(new UserProfile());
        profile.setUser(user);
        profile.setFullName(dto.getFullName());
        profile.setAge(dto.getAge());
        profile.setGender(dto.getGender());
        profile.setHeight(dto.getHeight());
        profile.setWeight(dto.getWeight());
        profile.setFitnessGoal(dto.getFitnessGoal());
        profile.setActivityLevel(dto.getActivityLevel());
        profile.setMedicalConditions(dto.getMedicalConditions());
        profile.setFoodPreference(dto.getFoodPreference());
        profile.setWaterIntakeGoal(dto.getWaterIntakeGoal());
        profile.setSleepHoursGoal(dto.getSleepHoursGoal());
        profile.setWorkoutExperience(dto.getWorkoutExperience());

        profile.calculateBmi();

        UserProfile savedProfile = profileRepository.save(profile);

        FitnessPlan generatedPlan = aiService.generateFitnessPlan(savedProfile);
        
        FitnessPlan existingPlan = fitnessPlanRepository.findByUserId(userId).orElse(null);
        if (existingPlan != null) {
            existingPlan.setCaloriesTarget(generatedPlan.getCaloriesTarget());
            existingPlan.setDietPlanJson(generatedPlan.getDietPlanJson());
            existingPlan.setWorkoutPlanJson(generatedPlan.getWorkoutPlanJson());
            fitnessPlanRepository.save(existingPlan);
        } else {
            fitnessPlanRepository.save(generatedPlan);
        }

        return savedProfile;
    }
}
