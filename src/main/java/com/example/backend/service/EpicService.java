package com.example.backend.service;

import com.example.backend.dto.request.CreateEpicRequest;
import com.example.backend.dto.request.UpdateEpicRequest;
import com.example.backend.dto.response.EpicDto;
import com.example.backend.dto.response.PagedResponse;

public interface EpicService {
    EpicDto createEpic(CreateEpicRequest request);
    EpicDto updateEpic(Long id, UpdateEpicRequest request);
    void deleteEpic(Long id);
    EpicDto getEpicById(Long id);
    PagedResponse<EpicDto> listEpics(Long projectId, int page, int size, String sort);
}