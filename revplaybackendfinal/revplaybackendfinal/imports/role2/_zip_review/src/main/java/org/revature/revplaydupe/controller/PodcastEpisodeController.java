package org.revature.revplaydupe.controller;

import java.time.LocalDateTime;
import org.revature.revplaydupe.common.constants.ApiPaths;
import org.revature.revplaydupe.common.response.ApiResponse;
import org.revature.revplaydupe.dto.request.PodcastEpisodeCreateRequest;
import org.revature.revplaydupe.dto.request.PodcastEpisodeUpdateRequest;
import org.revature.revplaydupe.dto.response.PodcastEpisodeResponse;
import org.revature.revplaydupe.service.PodcastEpisodeService;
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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping(ApiPaths.PODCASTS + "/{podcastId}/episodes")
@Tag(name = "Role 2 - Podcast Episodes", description = "Podcast episode management APIs")
public class PodcastEpisodeController {
    private static final Logger log = LoggerFactory.getLogger(PodcastEpisodeController.class);
    private final PodcastEpisodeService service;

    public PodcastEpisodeController(PodcastEpisodeService service) {
        this.service = service;
    }

    @PostMapping(consumes = "multipart/form-data")
    @Operation(summary = "Create podcast episode with audio file")
    public ResponseEntity<ApiResponse<PodcastEpisodeResponse>> create(@PathVariable Long podcastId,
                                                                      @RequestPart("metadata") @Validated PodcastEpisodeCreateRequest request,
                                                                      @RequestPart("file") MultipartFile file) {
        log.info("API create episode for podcastId={}", podcastId);
        PodcastEpisodeResponse response = service.create(podcastId, request, file);
        return ResponseEntity.ok(success(response, "Episode created"));
    }

    @PutMapping("/{episodeId}")
    @Operation(summary = "Update podcast episode metadata")
    public ResponseEntity<ApiResponse<PodcastEpisodeResponse>> update(@PathVariable Long podcastId,
                                                                      @PathVariable Long episodeId,
                                                                      @Validated @RequestBody PodcastEpisodeUpdateRequest request) {
        log.info("API update episodeId={} for podcastId={}", episodeId, podcastId);
        PodcastEpisodeResponse response = service.update(podcastId, episodeId, request);
        return ResponseEntity.ok(success(response, "Episode updated"));
    }

    @GetMapping("/{episodeId}")
    @Operation(summary = "Get podcast episode")
    public ResponseEntity<ApiResponse<PodcastEpisodeResponse>> get(@PathVariable Long podcastId,
                                                                   @PathVariable Long episodeId) {
        log.info("API get episodeId={} for podcastId={}", episodeId, podcastId);
        PodcastEpisodeResponse response = service.get(podcastId, episodeId);
        return ResponseEntity.ok(success(response, "Episode fetched"));
    }

    @DeleteMapping("/{episodeId}")
    @Operation(summary = "Delete podcast episode")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long podcastId,
                                                    @PathVariable Long episodeId) {
        log.info("API delete episodeId={} for podcastId={}", episodeId, podcastId);
        service.delete(podcastId, episodeId);
        return ResponseEntity.ok(success(null, "Episode deleted"));
    }

    @GetMapping
    @Operation(summary = "List episodes by podcast")
    public ResponseEntity<ApiResponse<Page<PodcastEpisodeResponse>>> list(@PathVariable Long podcastId,
                                                                          Pageable pageable) {
        log.info("API list episodes for podcastId={}", podcastId);
        Page<PodcastEpisodeResponse> response = service.listByPodcast(podcastId, pageable);
        return ResponseEntity.ok(success(response, "Episodes fetched"));
    }

    @PutMapping(value = "/{episodeId}/audio", consumes = "multipart/form-data")
    @Operation(summary = "Replace podcast episode audio file")
    public ResponseEntity<ApiResponse<PodcastEpisodeResponse>> replaceAudio(@PathVariable Long podcastId,
                                                                            @PathVariable Long episodeId,
                                                                            @RequestPart("file") MultipartFile file) {
        log.info("API replace audio episodeId={} for podcastId={}", episodeId, podcastId);
        PodcastEpisodeResponse response = service.replaceAudio(podcastId, episodeId, file);
        return ResponseEntity.ok(success(response, "Episode audio replaced"));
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
