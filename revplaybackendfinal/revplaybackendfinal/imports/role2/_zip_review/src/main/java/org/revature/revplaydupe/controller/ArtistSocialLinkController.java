package org.revature.revplaydupe.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.revature.revplaydupe.common.constants.ApiPaths;
import org.revature.revplaydupe.common.response.ApiResponse;
import org.revature.revplaydupe.dto.request.ArtistSocialLinkCreateRequest;
import org.revature.revplaydupe.dto.request.ArtistSocialLinkUpdateRequest;
import org.revature.revplaydupe.dto.response.ArtistSocialLinkResponse;
import org.revature.revplaydupe.service.ArtistSocialLinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping(ApiPaths.ARTISTS + "/{artistId}/social-links")
@Tag(name = "Role 2 - Artist Social Links", description = "Artist social link management APIs")
public class ArtistSocialLinkController {
    private static final Logger log = LoggerFactory.getLogger(ArtistSocialLinkController.class);
    private final ArtistSocialLinkService service;

    public ArtistSocialLinkController(ArtistSocialLinkService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create social link for artist")
    public ResponseEntity<ApiResponse<ArtistSocialLinkResponse>> create(@PathVariable Long artistId,
                                                                        @Validated @RequestBody ArtistSocialLinkCreateRequest request) {
        log.info("API create social link for artistId={}", artistId);
        ArtistSocialLinkResponse response = service.create(artistId, request);
        return ResponseEntity.ok(success(response, "Social link created"));
    }

    @GetMapping
    @Operation(summary = "List social links for artist")
    public ResponseEntity<ApiResponse<List<ArtistSocialLinkResponse>>> list(@PathVariable Long artistId) {
        log.info("API list social links for artistId={}", artistId);
        List<ArtistSocialLinkResponse> response = service.list(artistId);
        return ResponseEntity.ok(success(response, "Social links fetched"));
    }

    @PutMapping("/{linkId}")
    @Operation(summary = "Update social link for artist")
    public ResponseEntity<ApiResponse<ArtistSocialLinkResponse>> update(@PathVariable Long artistId,
                                                                        @PathVariable Long linkId,
                                                                        @Validated @RequestBody ArtistSocialLinkUpdateRequest request) {
        log.info("API update social linkId={} for artistId={}", linkId, artistId);
        ArtistSocialLinkResponse response = service.update(artistId, linkId, request);
        return ResponseEntity.ok(success(response, "Social link updated"));
    }

    @DeleteMapping("/{linkId}")
    @Operation(summary = "Delete social link for artist")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long artistId, @PathVariable Long linkId) {
        log.info("API delete social linkId={} for artistId={}", linkId, artistId);
        service.delete(artistId, linkId);
        return ResponseEntity.ok(success(null, "Social link deleted"));
    }

    private <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .data(data)
            .timestamp(LocalDateTime.now())
            .build();
    }
}
