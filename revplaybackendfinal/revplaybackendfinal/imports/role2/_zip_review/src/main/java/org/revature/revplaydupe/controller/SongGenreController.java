package org.revature.revplaydupe.controller;

import java.time.LocalDateTime;

import org.revature.revplaydupe.common.constants.ApiPaths;
import org.revature.revplaydupe.common.response.ApiResponse;
import org.revature.revplaydupe.dto.request.SongGenresRequest;
import org.revature.revplaydupe.service.SongGenreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping(ApiPaths.SONGS + "/{songId}/genres")
@Tag(name = "Role 2 - Song Genres", description = "Song genre assignment APIs")
public class SongGenreController {
    private static final Logger log = LoggerFactory.getLogger(SongGenreController.class);
    private final SongGenreService service;

    public SongGenreController(SongGenreService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Assign genres to song")
    public ResponseEntity<ApiResponse<Void>> assign(@PathVariable Long songId,
                                                    @Validated @RequestBody SongGenresRequest request) {
        log.info("API assign genres for songId={}", songId);
        service.replaceGenres(songId, request.getGenreIds());
        return ResponseEntity.ok(success("Genres assigned"));
    }

    @PutMapping
    @Operation(summary = "Replace genres for song")
    public ResponseEntity<ApiResponse<Void>> replace(@PathVariable Long songId,
                                                     @Validated @RequestBody SongGenresRequest request) {
        log.info("API replace genres for songId={}", songId);
        service.replaceGenres(songId, request.getGenreIds());
        return ResponseEntity.ok(success("Genres updated"));
    }

    private ApiResponse<Void> success(String message) {
        return ApiResponse.<Void>builder()
            .success(true)
            .message(message)
            .timestamp(LocalDateTime.now())
            .build();
    }
}
