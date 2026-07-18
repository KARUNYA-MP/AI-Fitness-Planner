package com.fitplanner.controller;

import com.fitplanner.dto.ChatRequest;
import com.fitplanner.dto.ChatResponse;
import com.fitplanner.model.ChatMessage;
import com.fitplanner.model.User;
import com.fitplanner.model.UserProfile;
import com.fitplanner.repository.ChatMessageRepository;
import com.fitplanner.repository.UserProfileRepository;
import com.fitplanner.repository.UserRepository;
import com.fitplanner.service.AIService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository profileRepository;

    @Autowired
    private AIService aiService;

    @GetMapping
    public ResponseEntity<?> getChatHistory(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized access."));
        }

        List<ChatResponse> history = chatMessageRepository.findByUserIdOrderByCreatedAtAsc(userId)
                .stream()
                .map(msg -> new ChatResponse(msg.getSender(), msg.getMessage(), msg.getCreatedAt()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(history);
    }

    @PostMapping
    public ResponseEntity<?> sendMessage(@RequestBody ChatRequest request, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized access."));
        }

        if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Message cannot be empty."));
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Please complete health profile assessment before chatting."));

        // Save User message
        ChatMessage userMsg = new ChatMessage(user, "USER", request.getMessage().trim());
        chatMessageRepository.save(userMsg);

        // Load chat history for AI context
        List<ChatMessage> history = chatMessageRepository.findByUserIdOrderByCreatedAtAsc(userId);

        // Generate response
        String aiResponseText = aiService.getChatbotResponse(profile, history, request.getMessage().trim());

        // Save AI message
        ChatMessage aiMsg = new ChatMessage(user, "AI", aiResponseText);
        chatMessageRepository.save(aiMsg);

        return ResponseEntity.ok(new ChatResponse("AI", aiResponseText, LocalDateTime.now()));
    }
}
