package com.fitplanner.service;

import com.fitplanner.dto.LogEntryDto;
import com.fitplanner.model.DailyLog;
import com.fitplanner.model.User;
import com.fitplanner.repository.DailyLogRepository;
import com.fitplanner.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class DailyLogService {

    @Autowired
    private DailyLogRepository dailyLogRepository;

    @Autowired
    private UserRepository userRepository;

    public List<DailyLog> getLogsForUser(Long userId) {
        return dailyLogRepository.findByUserIdOrderByLogDateAsc(userId);
    }

    public List<DailyLog> getLogsBetween(Long userId, LocalDate start, LocalDate end) {
        return dailyLogRepository.findByUserIdAndLogDateBetweenOrderByLogDateAsc(userId, start, end);
    }

    public Optional<DailyLog> getLogByDate(Long userId, LocalDate date) {
        return dailyLogRepository.findByUserIdAndLogDate(userId, date);
    }

    @Transactional
    public DailyLog saveDailyLog(Long userId, LogEntryDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        LocalDate date = dto.getLogDate() != null ? dto.getLogDate() : LocalDate.now();

        DailyLog log = dailyLogRepository.findByUserIdAndLogDate(userId, date)
                .orElse(new DailyLog());

        log.setUser(user);
        log.setLogDate(date);
        
        if (dto.getCurrentWeight() != null) {
            log.setCurrentWeight(dto.getCurrentWeight());
        }
        if (dto.getWaterIntake() != null) {
            log.setWaterIntake(dto.getWaterIntake());
        }
        if (dto.getCaloriesConsumed() != null) {
            log.setCaloriesConsumed(dto.getCaloriesConsumed());
        }
        if (dto.getCaloriesBurned() != null) {
            log.setCaloriesBurned(dto.getCaloriesBurned());
        }
        if (dto.getWorkoutCompleted() != null) {
            log.setWorkoutCompleted(dto.getWorkoutCompleted());
        }
        if (dto.getSleepHours() != null) {
            log.setSleepHours(dto.getSleepHours());
        }
        if (dto.getBodyMeasurementsJson() != null) {
            log.setBodyMeasurementsJson(dto.getBodyMeasurementsJson());
        }

        return dailyLogRepository.save(log);
    }
}
