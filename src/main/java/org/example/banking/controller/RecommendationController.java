package org.example.banking.controller;

import lombok.RequiredArgsConstructor;
import org.example.banking.dto.response.ApiResponse;
import org.example.banking.dto.response.RecommendationResponse;
import org.example.banking.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    // Get saved recommendations
    @GetMapping
    public ResponseEntity<ApiResponse<List<RecommendationResponse>>> getMyRecommendations() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        recommendationService.getMyRecommendations()));
    }

    // Generate fresh recommendations based on current data
    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<List<RecommendationResponse>>> generate() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        recommendationService.generateRecommendations(),
                        "Recommendations generated!"));
    }
}