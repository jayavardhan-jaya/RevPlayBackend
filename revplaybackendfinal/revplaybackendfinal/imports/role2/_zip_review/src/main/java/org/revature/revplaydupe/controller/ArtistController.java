package org.revature.revplaydupe.controller;

import org.revature.revplaydupe.common.constants.ApiPaths;
import org.revature.revplaydupe.common.response.ApiResponse;
import org.revature.revplaydupe.dto.request.ArtistCreateRequest;
import org.revature.revplaydupe.dto.request.ArtistUpdateRequest;
import org.revature.revplaydupe.dto.request.ArtistVerifyRequest;
import org.revature.revplaydupe.dto.response.ArtistResponse;
import org.revature.revplaydupe.dto.response.ArtistSummaryResponse;
import org.revature.revplaydupe.service.ArtistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

@RestController
@RequestMapping(ApiPaths.ARTISTS)
@Tag(name = "Role 2 - Artists", description = "Artist profile management APIs")
public class ArtistController {
    private static final Logger log = LoggerFactory.getLogger(ArtistController.class);
    private final ArtistService artistService;

    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }

    @PostMapping
    @Operation(summary = "Create artist profile")
    public ResponseEntity<ApiResponse<ArtistResponse>> create(@Validated @RequestBody ArtistCreateRequest request) {
        log.info("API create artist");
        ArtistResponse response = artistService.createArtist(request);
        return ResponseEntity.ok(success(response, "Artist created"));
    }

    @PutMapping("/{artistId}")
    @Operation(summary = "Update artist profile")
    public ResponseEntity<ApiResponse<ArtistResponse>> update(@PathVariable Long artistId,
                                                              @Validated @RequestBody ArtistUpdateRequest request) {
        log.info("API update artistId={}", artistId);
        ArtistResponse response = artistService.updateArtist(artistId, request);
        return ResponseEntity.ok(success(response, "Artist updated"));
    }

    @GetMapping("/{artistId}")
    @Operation(summary = "Get artist profile")
    public ResponseEntity<ApiResponse<ArtistResponse>> get(@PathVariable Long artistId) {
        log.info("API get artistId={}", artistId);
        ArtistResponse response = artistService.getArtist(artistId);
        return ResponseEntity.ok(success(response, "Artist fetched"));
    }

    @PatchMapping("/{artistId}/verify")
    @Operation(summary = "Verify artist profile (admin only)")
    public ResponseEntity<ApiResponse<ArtistResponse>> verify(@PathVariable Long artistId,
                                                              @Validated @RequestBody ArtistVerifyRequest request) {
        log.info("API verify artistId={}", artistId);
        ArtistResponse response = artistService.verifyArtist(artistId, request);
        return ResponseEntity.ok(success(response, "Artist verification updated"));
    }

    @GetMapping("/{artistId}/summary")
    @Operation(summary = "Get artist summary stats")
    public ResponseEntity<ApiResponse<ArtistSummaryResponse>> summary(@PathVariable Long artistId) {
        log.info("API summary artistId={}", artistId);
        ArtistSummaryResponse response = artistService.getSummary(artistId);
        return ResponseEntity.ok(successGeneric(response, "Artist summary fetched"));
    }

    private ApiResponse<ArtistResponse> success(ArtistResponse data, String message) {
        return ApiResponse.<ArtistResponse>builder()
            .success(true)
            .message(message)
            .data(data)
            .timestamp(LocalDateTime.now())
            .build();
    }

    private <T> ApiResponse<T> successGeneric(T data, String message) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .data(data)
            .timestamp(LocalDateTime.now())
            .build();
    }
}
