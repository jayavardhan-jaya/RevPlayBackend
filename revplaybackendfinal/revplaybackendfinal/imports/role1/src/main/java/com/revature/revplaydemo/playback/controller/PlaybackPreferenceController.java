package com.revature.revplaydemo.playback.controller;

import com.revature.revplaydemo.playback.dto.request.RepeatModeRequest;
import com.revature.revplaydemo.playback.dto.response.PlaybackPreferenceDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import com.revature.revplaydemo.playback.service.PlaybackPreferenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/playback/preferences")
@Tag(name = "Role 4 - Playback Preferences", description = "User playback preference APIs")
public class PlaybackPreferenceController {

    private final PlaybackPreferenceService playbackPreferenceService;

    public PlaybackPreferenceController(PlaybackPreferenceService playbackPreferenceService) {
        this.playbackPreferenceService = playbackPreferenceService;
    }

    @PostMapping("/repeat-mode")
    @Operation(summary = "Set repeat mode for user")
    public ResponseEntity<PlaybackPreferenceDto> setRepeatMode(@Valid @RequestBody RepeatModeRequest request) {
        return ResponseEntity.ok(playbackPreferenceService.setRepeatMode(request.userId(), request.repeatMode()));
    }

    @GetMapping("/repeat-mode/{userId}")
    @Operation(summary = "Get repeat mode for user")
    public ResponseEntity<PlaybackPreferenceDto> getRepeatMode(@PathVariable Long userId) {
        return ResponseEntity.ok(playbackPreferenceService.getRepeatMode(userId));
    }
}
