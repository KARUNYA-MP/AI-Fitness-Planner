package com.fitplanner.controller;

import com.fitplanner.dto.LogEntryDto;
import com.fitplanner.model.DailyLog;
import com.fitplanner.service.DailyLogService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/daily-log")
public class DailyLogController {

    @Autowired
    private DailyLogService dailyLogService;

    @GetMapping
    public ResponseEntity<?> getLogs(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized access."));
        }
        List<DailyLog> logs = dailyLogService.getLogsForUser(userId);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/today")
    public ResponseEntity<?> getTodayLog(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized access."));
        }
        DailyLog log = dailyLogService.getLogByDate(userId, LocalDate.now()).orElse(new DailyLog());
        return ResponseEntity.ok(log);
    }

    @GetMapping("/range")
    public ResponseEntity<?> getLogsRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized access."));
        }
        List<DailyLog> logs = dailyLogService.getLogsBetween(userId, startDate, endDate);
        return ResponseEntity.ok(logs);
    }

    @PostMapping
    public ResponseEntity<?> saveLog(@Valid @RequestBody LogEntryDto dto, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized access."));
        }
        try {
            DailyLog savedLog = dailyLogService.saveDailyLog(userId, dto);
            return ResponseEntity.ok(savedLog);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
