package com.fitplanner.repository;

import com.fitplanner.model.FitnessPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FitnessPlanRepository extends JpaRepository<FitnessPlan, Long> {
    Optional<FitnessPlan> findByUserId(Long userId);
}
