package com.revature.revplaydemo.playback.controller;

import com.revature.revplaydemo.playback.dto.response.ForYouRecommendationsDto;
import com.revature.revplaydemo.playback.dto.response.SongRecommendationDto;
import com.revature.revplaydemo.playback.service.RecommendationService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/similar/{songId}")
    public ResponseEntity<List<SongRecommendationDto>> similarSongs(
            @PathVariable Long songId,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(recommendationService.similarSongs(songId, limit));
    }

    @GetMapping("/for-you/{userId}")
    public ResponseEntity<ForYouRecommendationsDto> forYou(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(recommendationService.forUser(userId, limit));
    }
}


