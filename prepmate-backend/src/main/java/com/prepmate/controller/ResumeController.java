package com.prepmate.controller;

import com.prepmate.repository.UserRepository;
import com.prepmate.service.ResumeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    private final ResumeService resumeService;
    private final UserRepository userRepository;

    public ResumeController(ResumeService resumeService, UserRepository userRepository) {
        this.resumeService = resumeService;
        this.userRepository = userRepository;
    }

    @PostMapping(value = "/analyze", produces = "application/json")
    public ResponseEntity<?> analyze(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            throw new AccessDeniedException("Authentication required");
        }
        userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new AccessDeniedException("User not found"));

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", "File is empty"));
        }
        if (!"application/pdf".equals(file.getContentType())) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", "Only PDF files are supported"));
        }

        String analysis = resumeService.analyzeResume(file);
        return ResponseEntity.ok(analysis);
    }
}
