package com.example.backend.controller;


import com.example.backend.dto.request.CreateEpicRequest;
import com.example.backend.dto.request.UpdateEpicRequest;
import com.example.backend.dto.response.EpicDto;
import com.example.backend.dto.response.PagedResponse;
import com.example.backend.exception.*;
import com.example.backend.service.*;
import com.example.backend.util.BandwidthLimiter;
import io.github.bucket4j.*;
import jakarta.validation.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.*;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/projects/{projectId}/epics")
public class EpicController {

    private final EpicService epicService;
    private final BandwidthLimiter limiter;

    public EpicController(EpicService epicService) {
        this.epicService = epicService;
        this.limiter = BandwidthLimiter.newBuilder()
                .withLimit(100)
                .withDuration(Duration.ofSeconds(60))
                .build();
    }

    @PostMapping
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<EpicDto> createEpic(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateEpicRequest request
    ) {
        if (!projectId.equals(request.projectId())) {
            throw new IllegalArgumentException("Project ID mismatch");
        }
        limiter.consumeOrThrow(5);
        return new ResponseEntity<>(epicService.createEpic(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<EpicDto> updateEpic(
            @PathVariable Long projectId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateEpicRequest request
    ) {
        EpicDto epic = epicService.getEpicById(id);
        if (!projectId.equals(epic.projectId())) {
            throw new IllegalArgumentException("Epic does not belong to project");
        }
        limiter.consumeOrThrow(5);
        return ResponseEntity.ok(epicService.updateEpic(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'DELETE')")
    public ResponseEntity<Void> deleteEpic(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        EpicDto epic = epicService.getEpicById(id);
        if (!projectId.equals(epic.projectId())) {
            throw new IllegalArgumentException("Epic does not belong to project");
        }
        limiter.consumeOrThrow(5);
        epicService.deleteEpic(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'READ')")
    public ResponseEntity<EpicDto> getEpicById(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        EpicDto epic = epicService.getEpicById(id);
        if (!projectId.equals(epic.projectId())) {
            throw new IllegalArgumentException("Epic does not belong to project");
        }
        limiter.consumeOrThrow(1);
        return ResponseEntity.ok(epic);
    }

    @GetMapping
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'READ')")
    public ResponseEntity<PagedResponse<EpicDto>> listEpics(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String sort
    ) {
        limiter.consumeOrThrow(10);
        return ResponseEntity.ok(epicService.listEpics(projectId, page, size, sort));
    }
}