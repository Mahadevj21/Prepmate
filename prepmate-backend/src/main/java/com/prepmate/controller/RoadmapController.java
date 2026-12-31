package com.prepmate.controller;

import com.prepmate.dto.GenerateRoadmapRequest;
import com.prepmate.model.Roadmap;
import com.prepmate.model.User;
import com.prepmate.repository.UserRepository;
import com.prepmate.service.RoadmapService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roadmap")
public class RoadmapController {

    private final RoadmapService roadmapService;
    private final UserRepository userRepository;

    public RoadmapController(RoadmapService roadmapService, UserRepository userRepository) {
        this.roadmapService = roadmapService;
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
    public ResponseEntity<Roadmap> generate(
            @Valid @RequestBody GenerateRoadmapRequest request,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        Roadmap saved = roadmapService.generateRoadmap(request.getGoal(), user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/history")
    public ResponseEntity<List<Roadmap>> getMyHistory(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        List<Roadmap> roadmaps = roadmapService.getUserRoadmaps(user.getId());
        return ResponseEntity.ok(roadmaps);
    }

    @GetMapping("/history/{userId}")
    public ResponseEntity<List<Roadmap>> getHistory(
            @PathVariable Long userId,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        if (!user.getId().equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
        List<Roadmap> roadmaps = roadmapService.getUserRoadmaps(user.getId());
        return ResponseEntity.ok(roadmaps);
    }
}
