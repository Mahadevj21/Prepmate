package com.prepmate.controller;

import com.prepmate.dto.EvaluateAnswerRequest;
import com.prepmate.dto.GenerateInterviewRequest;
import com.prepmate.model.Question;
import com.prepmate.model.InterviewSession;
import com.prepmate.model.User;
import com.prepmate.repository.UserRepository;
import com.prepmate.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    private final InterviewService interviewService;
    private final UserRepository userRepository;

    public InterviewController(InterviewService interviewService, UserRepository userRepository) {
        this.interviewService = interviewService;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            throw new AccessDeniedException("Authentication required");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new AccessDeniedException("User not found"));
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generate(
            @Valid @RequestBody GenerateInterviewRequest request,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        Map<String, Object> body = interviewService.generateQuestions(request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PostMapping("/evaluate")
    public ResponseEntity<Question> evaluate(
            @Valid @RequestBody EvaluateAnswerRequest request,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        Question updated = interviewService.evaluateAnswer(request.getQuestionId(), request.getUserAnswer(), user.getId());
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/history")
    public ResponseEntity<List<InterviewSession>> getMyHistory(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        List<InterviewSession> sessions = interviewService.getUserInterviewHistory(user.getId());
        return ResponseEntity.ok(sessions);
    }

    @GetMapping("/history/{userId}")
    public ResponseEntity<List<InterviewSession>> getHistory(
            @PathVariable Long userId,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        if (!user.getId().equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
        List<InterviewSession> sessions = interviewService.getUserInterviewHistory(user.getId());
        return ResponseEntity.ok(sessions);
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> getSession(
            @PathVariable Long sessionId,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        Map<String, Object> sessionData = interviewService.getSessionDetails(sessionId, user.getId());
        return ResponseEntity.ok(sessionData);
    }
}
