package com.fitplanner.service;

import com.fitplanner.model.FitnessPlan;
import com.fitplanner.repository.FitnessPlanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class FitnessPlanService {

    @Autowired
    private FitnessPlanRepository fitnessPlanRepository;

    public Optional<FitnessPlan> getPlanByUserId(Long userId) {
        return fitnessPlanRepository.findByUserId(userId);
    }
}
