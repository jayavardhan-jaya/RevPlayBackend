package com.revature.revplaydemo.discovery.controller;

import com.revature.revplaydemo.discovery.dto.request.SearchRequest;
import com.revature.revplaydemo.discovery.dto.response.PagedResponse;
import com.revature.revplaydemo.discovery.dto.response.SearchResultItemResponse;
import com.revature.revplaydemo.discovery.enums.SearchContentType;
import com.revature.revplaydemo.discovery.security.DiscoveryRateLimiterService;
import com.revature.revplaydemo.discovery.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/search")
@Tag(name = "Role 3 - Search", description = "Search and advanced filtering APIs")
public class SearchController {

    private static final Logger LOGGER = LoggerFactory.getLogger(SearchController.class);

    private final SearchService searchService;
    private final DiscoveryRateLimiterService discoveryRateLimiterService;

    public SearchController(SearchService searchService, DiscoveryRateLimiterService discoveryRateLimiterService) {
        this.searchService = searchService;
        this.discoveryRateLimiterService = discoveryRateLimiterService;
    }

    @GetMapping
    @Operation(summary = "Search across songs, albums, artists, podcasts and episodes")
    public ResponseEntity<PagedResponse<SearchResultItemResponse>> search(
            @RequestParam("q") String query,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "genreId", required = false) Long genreId,
            @RequestParam(value = "releaseDateFrom", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate releaseDateFrom,
            @RequestParam(value = "releaseDateTo", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate releaseDateTo,
            @RequestParam(value = "artistType", required = false) String artistType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "releaseDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            HttpServletRequest httpServletRequest
    ) {
        LOGGER.info("Received search request with type={}, page={}, size={}", type, page, size);
        String clientKey = resolveClientKey(httpServletRequest);
        discoveryRateLimiterService.ensureWithinLimit(
                "search:" + clientKey,
                60,
                60,
                "Too many search requests. Please try again later."
        );
        SearchRequest request = new SearchRequest(
                query,
                SearchContentType.from(type),
                genreId,
                releaseDateFrom,
                releaseDateTo,
                artistType,
                page,
                size,
                sortBy,
                sortDir
        );
        return ResponseEntity.ok(searchService.search(request));
    }

    private String resolveClientKey(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        String remote = request.getRemoteAddr();
        return remote == null || remote.isBlank() ? "unknown" : remote;
    }
}
