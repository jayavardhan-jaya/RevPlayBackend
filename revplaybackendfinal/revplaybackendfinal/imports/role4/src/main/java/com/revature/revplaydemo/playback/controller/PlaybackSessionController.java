package com.revature.revplaydemo.playback.controller;

import com.revature.revplaydemo.playback.dto.request.PlaybackPauseRequest;
import com.revature.revplaydemo.playback.dto.request.PlaybackResumeRequest;
import com.revature.revplaydemo.playback.dto.request.PlaybackSeekRequest;
import com.revature.revplaydemo.playback.dto.response.PlaybackSessionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import com.revature.revplaydemo.playback.service.PlaybackSessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/playback/session")
@Tag(name = "Role 4 - Playback Session", description = "Pause/resume/seek playback session state")
public class PlaybackSessionController {

    private final PlaybackSessionService playbackSessionService;

    public PlaybackSessionController(PlaybackSessionService playbackSessionService) {
        this.playbackSessionService = playbackSessionService;
    }

    @PostMapping("/pause")
    @Operation(summary = "Pause current playback")
    public ResponseEntity<PlaybackSessionDto> pause(@Valid @RequestBody PlaybackPauseRequest request) {
        return ResponseEntity.ok(playbackSessionService.pause(request));
    }

    @PostMapping("/resume")
    @Operation(summary = "Resume paused playback")
    public ResponseEntity<PlaybackSessionDto> resume(@Valid @RequestBody PlaybackResumeRequest request) {
        return ResponseEntity.ok(playbackSessionService.resume(request.userId()));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get current playback session")
    public ResponseEntity<PlaybackSessionDto> getSession(@PathVariable Long userId) {
        return ResponseEntity.ok(playbackSessionService.get(userId));
    }

    @PostMapping("/seek")
    @Operation(summary = "Seek to a specific playback position")
    public ResponseEntity<PlaybackSessionDto> seek(@Valid @RequestBody PlaybackSeekRequest request) {
        return ResponseEntity.ok(playbackSessionService.seek(request));
    }
}


