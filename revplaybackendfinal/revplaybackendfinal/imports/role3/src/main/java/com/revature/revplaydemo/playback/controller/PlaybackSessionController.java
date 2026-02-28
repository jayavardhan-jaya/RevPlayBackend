package com.revature.revplaydemo.playback.controller;

import com.revature.revplaydemo.playback.dto.request.PlaybackPauseRequest;
import com.revature.revplaydemo.playback.dto.request.PlaybackResumeRequest;
import com.revature.revplaydemo.playback.dto.request.PlaybackSeekRequest;
import com.revature.revplaydemo.playback.dto.response.PlaybackSessionDto;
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
public class PlaybackSessionController {

    private final PlaybackSessionService playbackSessionService;

    public PlaybackSessionController(PlaybackSessionService playbackSessionService) {
        this.playbackSessionService = playbackSessionService;
    }

    @PostMapping("/pause")
    public ResponseEntity<PlaybackSessionDto> pause(@Valid @RequestBody PlaybackPauseRequest request) {
        return ResponseEntity.ok(playbackSessionService.pause(request));
    }

    @PostMapping("/resume")
    public ResponseEntity<PlaybackSessionDto> resume(@Valid @RequestBody PlaybackResumeRequest request) {
        return ResponseEntity.ok(playbackSessionService.resume(request.userId()));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<PlaybackSessionDto> getSession(@PathVariable Long userId) {
        return ResponseEntity.ok(playbackSessionService.get(userId));
    }

    @PostMapping("/seek")
    public ResponseEntity<PlaybackSessionDto> seek(@Valid @RequestBody PlaybackSeekRequest request) {
        return ResponseEntity.ok(playbackSessionService.seek(request));
    }
}


