package org.revature.revplaydupe.controller;

import org.revature.revplaydupe.common.constants.ApiPaths;
import org.revature.revplaydupe.util.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaTypeFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping(ApiPaths.FILES)
@Tag(name = "Role 2 - Files", description = "File streaming endpoints for songs, podcasts and images")
public class FileController {
    private static final Logger log = LoggerFactory.getLogger(FileController.class);
    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/songs/{fileName}")
    @Operation(summary = "Stream song audio file")
    public ResponseEntity<Resource> getSong(@PathVariable String fileName) {
        log.info("API get song file={}", fileName);
        Resource resource = fileStorageService.loadSong(fileName);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
            .body(resource);
    }

    @GetMapping("/podcasts/{fileName}")
    @Operation(summary = "Stream podcast audio file")
    public ResponseEntity<Resource> getPodcast(@PathVariable String fileName) {
        log.info("API get podcast file={}", fileName);
        Resource resource = fileStorageService.loadPodcast(fileName);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
            .body(resource);
    }

    @GetMapping("/images/{fileName}")
    @Operation(summary = "Stream image file")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        log.info("API get image file={}", fileName);
        Resource resource = fileStorageService.loadImage(fileName);
        MediaType imageMediaType = MediaTypeFactory.getMediaType(fileName)
            .orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok()
            .contentType(imageMediaType)
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
            .body(resource);
    }
}
