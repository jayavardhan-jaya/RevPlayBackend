package com.revature.revplaydemo.playback.controller;

import com.revature.revplaydemo.playback.dto.request.QueueAddRequest;
import com.revature.revplaydemo.playback.dto.response.QueueItemDto;
import com.revature.revplaydemo.playback.dto.request.QueueReorderRequest;
import jakarta.validation.Valid;
import com.revature.revplaydemo.playback.service.QueueService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/queue")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @PostMapping
    public ResponseEntity<QueueItemDto> addToQueue(@Valid @RequestBody QueueAddRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(queueService.addToQueue(request));
    }

    @DeleteMapping("/{queueId}")
    public ResponseEntity<Void> removeFromQueue(@PathVariable Long queueId) {
        queueService.removeFromQueue(queueId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/reorder")
    public ResponseEntity<List<QueueItemDto>> reorderQueue(@Valid @RequestBody QueueReorderRequest request) {
        return ResponseEntity.ok(queueService.reorder(request));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<QueueItemDto>> getQueue(@PathVariable Long userId) {
        return ResponseEntity.ok(queueService.getQueue(userId));
    }

    @PostMapping("/{userId}/shuffle")
    public ResponseEntity<List<QueueItemDto>> shuffleQueue(@PathVariable Long userId) {
        return ResponseEntity.ok(queueService.shuffle(userId));
    }

    @GetMapping("/{userId}/next")
    public ResponseEntity<QueueItemDto> next(
            @PathVariable Long userId,
            @RequestParam Long currentQueueId
    ) {
        return ResponseEntity.ok(queueService.next(userId, currentQueueId));
    }

    @GetMapping("/{userId}/previous")
    public ResponseEntity<QueueItemDto> previous(
            @PathVariable Long userId,
            @RequestParam Long currentQueueId
    ) {
        return ResponseEntity.ok(queueService.previous(userId, currentQueueId));
    }
}


