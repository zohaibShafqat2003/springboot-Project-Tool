package com.example.backend.controller;

import com.example.backend.dto.request.CreateSprintRequest;
import com.example.backend.dto.request.UpdateSprintRequest;
import com.example.backend.dto.response.PagedResponse;
import com.example.backend.dto.response.SprintDto;
import com.example.backend.service.*;
import com.example.backend.util.BandwidthLimiter;
import jakarta.validation.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.*;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/projects/{projectId}/sprints")
public class SprintController {

    private final SprintService sprintService;
    private final BandwidthLimiter limiter;

    public SprintController(SprintService sprintService) {
        this.sprintService = sprintService;
        this.limiter = BandwidthLimiter.newBuilder()
                .withLimit(100)
                .withDuration(Duration.ofSeconds(60))
                .build();
    }

    @PostMapping
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<SprintDto> createSprint(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateSprintRequest request
    ) {
        limiter.consumeOrThrow(5);
        return new ResponseEntity<>(sprintService.createSprint(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<SprintDto> updateSprint(
            @PathVariable Long projectId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateSprintRequest request
    ) {
        limiter.consumeOrThrow(2);
        return ResponseEntity.ok(sprintService.updateSprint(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'DELETE')")
    public ResponseEntity<Void> deleteSprint(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        limiter.consumeOrThrow(2);
        sprintService.deleteSprint(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'READ')")
    public ResponseEntity<SprintDto> getSprintById(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        limiter.consumeOrThrow(1);
        return ResponseEntity.ok(sprintService.getSprintById(id));
    }

    @GetMapping
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'READ')")
    public ResponseEntity<PagedResponse<SprintDto>> listSprints(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String sort
    ) {
        limiter.consumeOrThrow(5);
        return ResponseEntity.ok(sprintService.listSprints(projectId, page, size, sort));
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<SprintDto> startSprint(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        limiter.consumeOrThrow(2);
        return ResponseEntity.ok(sprintService.startSprint(id));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<SprintDto> completeSprint(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        limiter.consumeOrThrow(2);
        return ResponseEntity.ok(sprintService.completeSprint(id));
    }

    @PostMapping("/{sprintId}/stories/{storyId}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<SprintDto> addStoryToSprint(
            @PathVariable Long projectId,
            @PathVariable Long sprintId,
            @PathVariable Long storyId
    ) {
        limiter.consumeOrThrow(2);
        return ResponseEntity.ok(sprintService.addStoryToSprint(sprintId, storyId));
    }

    @PostMapping("/{sprintId}/tasks/{taskId}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<SprintDto> addTaskToSprint(
            @PathVariable Long projectId,
            @PathVariable Long sprintId,
            @PathVariable Long taskId
    ) {
        limiter.consumeOrThrow(2);
        return ResponseEntity.ok(sprintService.addTaskToSprint(sprintId, taskId));
    }
}