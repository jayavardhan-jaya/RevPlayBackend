package org.revature.revplaydupe.controller;

import java.time.LocalDateTime;
import org.revature.revplaydupe.common.constants.ApiPaths;
import org.revature.revplaydupe.common.response.ApiResponse;
import org.revature.revplaydupe.dto.request.SongCreateRequest;
import org.revature.revplaydupe.dto.request.SongUpdateRequest;
import org.revature.revplaydupe.dto.request.SongVisibilityRequest;
import org.revature.revplaydupe.dto.response.SongResponse;
import org.revature.revplaydupe.service.SongService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@Tag(name = "Role 2 - Songs", description = "Song upload and management APIs")
public class SongController {
    private static final Logger log = LoggerFactory.getLogger(SongController.class);
    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    @PostMapping(path = ApiPaths.SONGS, consumes = "multipart/form-data")
    @Operation(summary = "Upload a new song with metadata and audio file")
    public ResponseEntity<ApiResponse<SongResponse>> create(@RequestPart("metadata") @Validated SongCreateRequest request,
                                                            @RequestPart("file") MultipartFile file) {
        log.info("API create song");
        SongResponse response = songService.create(request, file);
        return ResponseEntity.ok(success(response, "Song created"));
    }

    @PutMapping(ApiPaths.SONGS + "/{songId}")
    @Operation(summary = "Update song metadata")
    public ResponseEntity<ApiResponse<SongResponse>> update(@PathVariable Long songId,
                                                            @Validated @RequestBody SongUpdateRequest request) {
        log.info("API update songId={}", songId);
        SongResponse response = songService.update(songId, request);
        return ResponseEntity.ok(success(response, "Song updated"));
    }

    @GetMapping(ApiPaths.SONGS + "/{songId}")
    @Operation(summary = "Get song details")
    public ResponseEntity<ApiResponse<SongResponse>> get(@PathVariable Long songId) {
        log.info("API get songId={}", songId);
        SongResponse response = songService.get(songId);
        return ResponseEntity.ok(success(response, "Song fetched"));
    }

    @DeleteMapping(ApiPaths.SONGS + "/{songId}")
    @Operation(summary = "Soft delete a song")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long songId) {
        log.info("API delete songId={}", songId);
        songService.delete(songId);
        return ResponseEntity.ok(success(null, "Song deleted"));
    }

    @GetMapping(ApiPaths.ARTISTS + "/{artistId}/songs")
    @Operation(summary = "List songs by artist")
    public ResponseEntity<ApiResponse<Page<SongResponse>>> listByArtist(@PathVariable Long artistId,
                                                                        Pageable pageable) {
        log.info("API list songs for artistId={}", artistId);
        Page<SongResponse> response = songService.listByArtist(artistId, pageable);
        return ResponseEntity.ok(success(response, "Songs fetched"));
    }

    @PatchMapping(ApiPaths.SONGS + "/{songId}/visibility")
    @Operation(summary = "Update song visibility and active flag")
    public ResponseEntity<ApiResponse<SongResponse>> updateVisibility(@PathVariable Long songId,
                                                                      @Validated @RequestBody SongVisibilityRequest request) {
        log.info("API update visibility songId={}", songId);
        SongResponse response = songService.updateVisibility(songId, request);
        return ResponseEntity.ok(success(response, "Song visibility updated"));
    }

    @PutMapping(value = ApiPaths.SONGS + "/{songId}/audio", consumes = "multipart/form-data")
    @Operation(summary = "Replace song audio file")
    public ResponseEntity<ApiResponse<SongResponse>> replaceAudio(@PathVariable Long songId,
                                                                  @RequestPart("file") MultipartFile file) {
        log.info("API replace audio songId={}", songId);
        SongResponse response = songService.replaceAudio(songId, file);
        return ResponseEntity.ok(success(response, "Song audio replaced"));
    }

    // Genre mapping moved to SongGenreController

    private <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .data(data)
            .timestamp(LocalDateTime.now())
            .build();
    }
}
