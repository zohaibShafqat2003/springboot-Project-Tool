package com.example.backend.controller;

import com.example.backend.dto.*;
import com.example.backend.dto.request.CreateTaskRequest;
import com.example.backend.dto.request.TaskFilterRequest;
import com.example.backend.dto.request.UpdateTaskRequest;
import com.example.backend.dto.response.PagedResponse;
import com.example.backend.dto.response.TaskDto;
import com.example.backend.service.*;
import com.example.backend.util.BandwidthLimiter;
import io.github.bucket4j.*;
import jakarta.validation.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.*;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api")
public class TaskController {

    private final TaskService taskService;
    private final BandwidthLimiter limiter;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
        this.limiter = BandwidthLimiter.newBuilder()
                .withLimit(100)
                .withDuration(Duration.ofSeconds(60))
                .build();
    }

    @PostMapping("/projects/{projectId}/tasks")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<TaskDto> createTask(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateTaskRequest request
    ) {
        limiter.consumeOrThrow(5);
        return new ResponseEntity<>(taskService.createTask(request), HttpStatus.CREATED);
    }

    @PutMapping("/tasks/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<TaskDto> updateTask(
            @PathVariable Long projectId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request
    ) {
        limiter.consumeOrThrow(2);
        return ResponseEntity.ok(taskService.updateTask(id, request));
    }

    @DeleteMapping("/tasks/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'DELETE')")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        limiter.consumeOrThrow(5);
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tasks/{id}")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'READ')")
    public ResponseEntity<TaskDto> getTaskById(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        limiter.consumeOrThrow(1);
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @GetMapping("/projects/{projectId}/tasks")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'READ')")
    public ResponseEntity<PagedResponse<TaskDto>> listTasks(
            @PathVariable Long projectId,
            @Valid TaskFilterRequest request
    ) {
        limiter.consumeOrThrow(5);
        return ResponseEntity.ok(taskService.listTasks(request));
    }

    @PatchMapping("/tasks/{id}/status")
    @PreAuthorize("hasPermission(#projectId, 'com.example.backend.model.Project', 'WRITE')")
    public ResponseEntity<TaskDto> updateTaskStatus(
            @PathVariable Long projectId,
            @PathVariable Long id,
            @RequestParam String status
    ) {
        limiter.consumeOrThrow(2);
        return ResponseEntity.ok(taskService.updateTaskStatus(id, status));
    }
}