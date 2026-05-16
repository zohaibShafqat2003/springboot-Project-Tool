package com.example.backend.service;

import com.example.backend.dto.request.CreateProjectRequest;
import com.example.backend.dto.request.UpdateProjectRequest;
import com.example.backend.dto.response.ProjectDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ProjectService {
    ProjectDto createProject(CreateProjectRequest req);
    ProjectDto updateProject(Long id, UpdateProjectRequest req);
    void deleteProject(Long id);
    ProjectDto getProjectById(Long id);
    Page<ProjectDto> listProjects(
            Pageable pageable,
            String searchTerm,
            String name,
            Integer durationDays,
            LocalDate startDateAfter,
            LocalDate startDateBefore,
            LocalDate endDateAfter,
            LocalDate endDateBefore,
            BigDecimal minBudget,
            BigDecimal maxBudget,
            Long countryId,
            Long cityId,
            Long clientId,
            String clientName,
            List<Long> teamMemberIds
    );
    Page<ProjectDto> listMyProjects(Pageable pageable);
}