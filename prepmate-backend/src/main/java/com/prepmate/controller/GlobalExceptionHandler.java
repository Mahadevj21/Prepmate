package com.prepmate.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String GENERIC_ERROR_MESSAGE =
            "An unexpected error occurred. Please try again later.";
    private static final String RATE_LIMIT_MESSAGE =
            "AI service rate limit reached. Please wait a moment and try again.";
    private static final String AI_UNAVAILABLE_MESSAGE =
            "AI service is temporarily unavailable. Please try again later.";

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Access denied"));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntime(RuntimeException ex) {
        String raw = ex.getMessage() != null ? ex.getMessage() : "";
        String lower = raw.toLowerCase();

        if (isRateLimitError(lower)) {
            log.warn("AI rate limit / quota error: {}", raw);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("message", RATE_LIMIT_MESSAGE));
        }

        if (lower.contains("email already exists")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Email already exists"));
        }
        if (lower.contains("user not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "User not found"));
        }
        if (lower.contains("question not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Question not found"));
        }
        if (lower.contains("session not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Session not found"));
        }
        if (lower.contains("invalid password")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Invalid password"));
        }
        if (lower.contains("could not extract any text from the provided pdf")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Could not extract any text from the provided PDF."));
        }
        if (lower.contains("no gemini api key configured")
                || lower.contains("could not reach gemini")
                || lower.contains("gemini service temporarily unavailable")
                || lower.contains("ai request failed")) {
            log.error("AI service unavailable", ex);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("message", AI_UNAVAILABLE_MESSAGE));
        }
        if (lower.contains("ai returned no valid questions")
                || lower.contains("could not parse")
                || lower.contains("gemini returned an empty or invalid response")) {
            log.error("AI response parsing/validation failed", ex);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message", "AI returned an invalid response. Please try again."));
        }

        log.error("Unhandled RuntimeException", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", GENERIC_ERROR_MESSAGE));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneric(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", GENERIC_ERROR_MESSAGE));
    }

    private static boolean isRateLimitError(String lowerMessage) {
        return lowerMessage.contains("resource_exhausted")
                || lowerMessage.contains("quota")
                || lowerMessage.contains("rate limit")
                || lowerMessage.contains("too many requests")
                || lowerMessage.contains("all api keys exhausted")
                || lowerMessage.contains("429");
    }
}
