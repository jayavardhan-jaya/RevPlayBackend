package com.revature.revplaydemo.playback.controller;

import com.revature.revplaydemo.playback.dto.response.PlayHistoryItemDto;
import com.revature.revplaydemo.playback.dto.request.TrackPlayRequest;
import jakarta.validation.Valid;
import com.revature.revplaydemo.playback.service.PlayHistoryService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class PlayHistoryController {

    private final PlayHistoryService playHistoryService;

    public PlayHistoryController(PlayHistoryService playHistoryService) {
        this.playHistoryService = playHistoryService;
    }

    @PostMapping("/play-history/track")
    public ResponseEntity<Void> trackPlay(@Valid @RequestBody TrackPlayRequest request) {
        playHistoryService.trackPlay(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/play-history/{userId}")
    public ResponseEntity<List<PlayHistoryItemDto>> getHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(playHistoryService.getHistory(userId));
    }

    @DeleteMapping("/play-history/{userId}")
    public ResponseEntity<Void> clearHistory(@PathVariable Long userId) {
        playHistoryService.clearHistory(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/recently-played/{userId}")
    public ResponseEntity<List<PlayHistoryItemDto>> recentlyPlayed(@PathVariable Long userId) {
        return ResponseEntity.ok(playHistoryService.recentlyPlayed(userId));
    }

}


