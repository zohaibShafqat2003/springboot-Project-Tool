package com.example.backend.controller;

import com.example.backend.dto.request.CreateStoryRequest;
import com.example.backend.dto.request.UpdateStoryRequest;
import com.example.backend.dto.response.PagedResponse;
import com.example.backend.dto.response.StoryDto;
import com.example.backend.exception.IllegalArgumentException;
import com.example.backend.exception.NotFoundException;
import com.example.backend.model.Epic;
import com.example.backend.service.StoryService;
import com.example.backend.util.BandwidthLimiter;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects/{projectId}/stories")
public class StoryController {

    private final StoryService storyService;
    private final BandwidthLimiter limiter;

    public StoryController(StoryService storyService, BandwidthLimiter limiter) {
        this.storyService = storyService;
        this.limiter = limiter;
    }

    @PostMapping
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<StoryDto> createStory(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateStoryRequest request
    ) {
        limiter.consumeOrThrow(5);
        return new ResponseEntity<>(storyService.createStory(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<StoryDto> updateStory(
            @PathVariable Long projectId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateStoryRequest request
    ) {
        StoryDto story = storyService.getStoryById(id);
        Epic epic = epicRepository.findById(story.epicId())
                .orElseThrow(() -> new NotFoundException("Epic not found: " + story.epicId()));
        if (!projectId.equals(epic.getProject().getId())) {
            throw new IllegalArgumentException("Story does not belong to project");
        }
        limiter.consumeOrThrow(5);
        return ResponseEntity.ok(storyService.updateStory(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'DELETE')")
    public ResponseEntity<Void> deleteStory(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        StoryDto story = storyService.getStoryById(id);
        Epic epic = epicRepository.findById(story.epicId())
                .orElseThrow(() -> new NotFoundException("Epic not found: " + story.epicId()));
        if (!projectId.equals(epic.getProject().getId())) {
            throw new IllegalArgumentException("Story does not belong to project");
        }
        limiter.consumeOrThrow(5);
        storyService.deleteStory(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'READ')")
    public ResponseEntity<StoryDto> getStoryById(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        StoryDto story = storyService.getStoryById(id);
        Epic epic = epicRepository.findById(story.epicId())
                .orElseThrow(() -> new NotFoundException("Epic not found: " + story.epicId()));
        if (!projectId.equals(epic.getProject().getId())) {
            throw new IllegalArgumentException("Story does not belong to project");
        }
        limiter.consumeOrThrow(1);
        return ResponseEntity.ok(story);
    }

    @GetMapping
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'READ')")
    public ResponseEntity<PagedResponse<StoryDto>> listStories(
            @PathVariable Long projectId,
            @RequestParam(required = false) Long epicId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String sort
    ) {
        limiter.consumeOrThrow(10);
        return ResponseEntity.ok(storyService.listStories(epicId, projectId, page, size, sort));
    }
}