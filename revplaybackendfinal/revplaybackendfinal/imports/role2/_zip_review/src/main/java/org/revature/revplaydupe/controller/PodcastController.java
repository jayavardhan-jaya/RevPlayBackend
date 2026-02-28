package org.revature.revplaydupe.controller;

import java.time.LocalDateTime;
import org.revature.revplaydupe.common.constants.ApiPaths;
import org.revature.revplaydupe.common.response.ApiResponse;
import org.revature.revplaydupe.dto.request.PodcastCreateRequest;
import org.revature.revplaydupe.dto.request.PodcastUpdateRequest;
import org.revature.revplaydupe.dto.response.PodcastResponse;
import org.revature.revplaydupe.service.PodcastService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
@Tag(name = "Role 2 - Podcasts", description = "Podcast management APIs")
public class PodcastController {
    private static final Logger log = LoggerFactory.getLogger(PodcastController.class);
    private final PodcastService service;

    public PodcastController(PodcastService service) {
        this.service = service;
    }

    @PostMapping(ApiPaths.PODCASTS)
    @Operation(summary = "Create podcast")
    public ResponseEntity<ApiResponse<PodcastResponse>> create(@Validated @RequestBody PodcastCreateRequest request) {
        log.info("API create podcast");
        PodcastResponse response = service.create(request);
        return ResponseEntity.ok(success(response, "Podcast created"));
    }

    @PutMapping(ApiPaths.PODCASTS + "/{podcastId}")
    @Operation(summary = "Update podcast")
    public ResponseEntity<ApiResponse<PodcastResponse>> update(@PathVariable Long podcastId,
                                                               @Validated @RequestBody PodcastUpdateRequest request) {
        log.info("API update podcastId={}", podcastId);
        PodcastResponse response = service.update(podcastId, request);
        return ResponseEntity.ok(success(response, "Podcast updated"));
    }

    @GetMapping(ApiPaths.PODCASTS + "/{podcastId}")
    @Operation(summary = "Get podcast details")
    public ResponseEntity<ApiResponse<PodcastResponse>> get(@PathVariable Long podcastId) {
        log.info("API get podcastId={}", podcastId);
        PodcastResponse response = service.get(podcastId);
        return ResponseEntity.ok(success(response, "Podcast fetched"));
    }

    @DeleteMapping(ApiPaths.PODCASTS + "/{podcastId}")
    @Operation(summary = "Delete podcast")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long podcastId) {
        log.info("API delete podcastId={}", podcastId);
        service.delete(podcastId);
        return ResponseEntity.ok(success(null, "Podcast deleted"));
    }

    @GetMapping(ApiPaths.ARTISTS + "/{artistId}/podcasts")
    @Operation(summary = "List podcasts by artist")
    public ResponseEntity<ApiResponse<Page<PodcastResponse>>> listByArtist(@PathVariable Long artistId,
                                                                           Pageable pageable) {
        log.info("API list podcasts for artistId={}", artistId);
        Page<PodcastResponse> response = service.listByArtist(artistId, pageable);
        return ResponseEntity.ok(success(response, "Podcasts fetched"));
    }

    @GetMapping(ApiPaths.PODCASTS + "/recommended")
    @Operation(summary = "List recommended podcasts")
    public ResponseEntity<ApiResponse<Page<PodcastResponse>>> listRecommended(Pageable pageable) {
        log.info("API list recommended podcasts");
        Page<PodcastResponse> response = service.listRecommended(pageable);
        return ResponseEntity.ok(success(response, "Recommended podcasts fetched"));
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
