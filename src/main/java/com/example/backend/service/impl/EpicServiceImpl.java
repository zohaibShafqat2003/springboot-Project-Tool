package com.example.backend.service.impl;

import com.example.backend.dto.request.CreateEpicRequest;
import com.example.backend.dto.request.UpdateEpicRequest;
import com.example.backend.dto.response.EpicDto;
import com.example.backend.dto.response.PagedResponse;
import com.example.backend.exception.NotFoundException;
import com.example.backend.model.Epic;
import com.example.backend.model.Project;
import com.example.backend.model.User;
import com.example.backend.repository.EpicRepository;
import com.example.backend.repository.ProjectRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.EpicService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.jsoup.Jsoup.clean;
import static org.jsoup.safety.Safelist.basic;

@Service
public class EpicServiceImpl implements EpicService {

    private final EpicRepository epicRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public EpicServiceImpl(
            EpicRepository epicRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.epicRepository = epicRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @Transactional
    @CacheEvict(value = "epics", allEntries = true)
    public EpicDto createEpic(CreateEpicRequest request) {
        Project project = projectRepository.findById(request.projectId())
                .orElseThrow(() -> new NotFoundException("Project not found: " + request.projectId()));
        if (epicRepository.existsByNameAndProjectId(request.name(), request.projectId())) {
            throw new IllegalArgumentException("Epic name already exists in project: " + request.name());
        }

        User user = userRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new NotFoundException("User not found"));

        Epic epic = new Epic();
        epic.setName(clean(request.name(), basic()));
        epic.setDescription(request.description() != null ? clean(request.description(), basic()) : null);
        epic.setProject(project);
        epic.setCreatedBy(user);

        epic = epicRepository.save(epic);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + project.getId() + "/epics", toDto(epic));
        return toDto(epic);
    }

    @Override
    @Transactional
    @CacheEvict(value = "epics", key = "#id")
    public EpicDto updateEpic(Long id, UpdateEpicRequest request) {
        Epic epic = epicRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Epic not found: " + id));

        if (!request.name().equals(epic.getName()) &&
                epicRepository.existsByNameAndProjectId(request.name(), epic.getProject().getId())) {
            throw new IllegalArgumentException("Epic name already exists in project: " + request.name());
        }

        epic.setName(clean(request.name(), basic()));
        epic.setDescription(request.description() != null ? clean(request.description(), basic()) : null);

        epic = epicRepository.save(epic);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + epic.getProject().getId() + "/epics", toDto(epic));
        return toDto(epic);
    }

    @Override
    @Transactional
    @CacheEvict(value = "epics", key = "#id")
    public void deleteEpic(Long id) {
        Epic epic = epicRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Epic not found: " + id));
        epicRepository.delete(epic);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + epic.getProject().getId() + "/epics",
                new EpicDto(id, null, null, null, null, null, null));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "epics", key = "#id")
    public EpicDto getEpicById(Long id) {
        Epic epic = epicRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Epic not found: " + id));
        return toDto(epic);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EpicDto> listEpics(Long projectId, int page, int size, String sort) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(parseSort(sort)));
        Page<Epic> epics = epicRepository.findByProjectId(projectId, pageable);
        List<EpicDto> dtos = epics.getContent().stream().map(this::toDto).toList();
        return new PagedResponse<>(
                dtos,
                epics.getNumber(),
                epics.getSize(),
                epics.getTotalElements(),
                epics.getTotalPages()
        );
    }

    private EpicDto toDto(Epic epic) {
        return new EpicDto(
                epic.getId(),
                epic.getName(),
                epic.getDescription(),
                epic.getProject().getId(),
                epic.getCreatedBy().getId(),
                epic.getCreatedAt(),
                epic.getUpdatedAt()
        );
    }

    private Sort parseSort(String sort) {
        if (sort == null || sort.trim().isEmpty() || !sort.contains(",")) {
            return Sort.by(Sort.Direction.ASC, "id");
        }
        String[] parts = sort.split(",");
        if (parts.length != 2 || parts[0].trim().isEmpty()) {
            return Sort.by(Sort.Direction.ASC, "id");
        }
        String field = parts[0].trim();
        Sort.Direction direction = parts[1].trim().equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(direction, field);
    }
}