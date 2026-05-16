package com.example.backend.service;

import com.example.backend.dto.*;
import com.example.backend.dto.request.CreateStoryRequest;
import com.example.backend.dto.request.UpdateStoryRequest;
import com.example.backend.dto.response.PagedResponse;
import com.example.backend.dto.response.StoryDto;

public interface StoryService {
    StoryDto createStory(CreateStoryRequest request);
    StoryDto updateStory(Long id, UpdateStoryRequest request);
    void deleteStory(Long id);
    StoryDto getStoryById(Long id);
    PagedResponse<StoryDto> listStories(Long epicId, Long projectId, int page, int size, String sort);
}