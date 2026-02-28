package org.revature.revplaydupe.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.revature.revplaydupe.common.constants.ApiPaths;
import org.revature.revplaydupe.common.response.ApiResponse;
import org.revature.revplaydupe.dto.request.PodcastCategoryCreateRequest;
import org.revature.revplaydupe.dto.response.PodcastCategoryResponse;
import org.revature.revplaydupe.service.PodcastCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping(ApiPaths.PODCAST_CATEGORIES)
@Tag(name = "Role 2 - Podcast Categories", description = "Podcast category management APIs")
public class PodcastCategoryController {
    private static final Logger log = LoggerFactory.getLogger(PodcastCategoryController.class);
    private final PodcastCategoryService service;

    public PodcastCategoryController(PodcastCategoryService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create podcast category")
    public ResponseEntity<ApiResponse<PodcastCategoryResponse>> create(@Validated @RequestBody PodcastCategoryCreateRequest request) {
        log.info("API create podcast category");
        PodcastCategoryResponse response = service.create(request);
        return ResponseEntity.ok(success(response, "Podcast category created"));
    }

    @GetMapping
    @Operation(summary = "List podcast categories")
    public ResponseEntity<ApiResponse<List<PodcastCategoryResponse>>> list() {
        log.info("API list podcast categories");
        List<PodcastCategoryResponse> response = service.list();
        return ResponseEntity.ok(success(response, "Podcast categories fetched"));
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
