package com.prepmate.dto;

import jakarta.validation.constraints.NotBlank;

public class GenerateRoadmapRequest {

    @NotBlank
    private String goal;

    private Long userId;

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
