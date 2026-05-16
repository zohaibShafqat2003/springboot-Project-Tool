package com.example.backend.service;

import com.example.backend.dto.*;
import com.example.backend.dto.request.CreateSprintRequest;
import com.example.backend.dto.request.UpdateSprintRequest;
import com.example.backend.dto.response.PagedResponse;
import com.example.backend.dto.response.SprintDto;

public interface SprintService {
    SprintDto createSprint(CreateSprintRequest request);
    SprintDto updateSprint(Long id, UpdateSprintRequest request);
    void deleteSprint(Long id);
    SprintDto getSprintById(Long id);
    PagedResponse<SprintDto> listSprints(Long projectId, int page, int size, String sort);
    SprintDto startSprint(Long id);
    SprintDto completeSprint(Long id);
    SprintDto addStoryToSprint(Long sprintId, Long storyId);
    SprintDto addTaskToSprint(Long sprintId, Long taskId);
}