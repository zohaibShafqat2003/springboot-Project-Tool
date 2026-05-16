package com.example.backend.service.impl;

import com.example.backend.dto.*;
import com.example.backend.dto.request.CreateSprintRequest;
import com.example.backend.dto.request.UpdateSprintRequest;
import com.example.backend.dto.response.PagedResponse;
import com.example.backend.dto.response.SprintDto;
import com.example.backend.exception.*;
import com.example.backend.model.*;
import com.example.backend.repository.*;
import com.example.backend.service.SprintService;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static org.jsoup.Jsoup.*;
import static org.jsoup.safety.Safelist.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SprintServiceImpl implements SprintService {

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;
    private final StoryRepository storyRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public SprintServiceImpl(
            SprintRepository sprintRepository,
            ProjectRepository projectRepository,
            StoryRepository storyRepository,
            TaskRepository taskRepository,
            UserRepository userRepository,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.sprintRepository = sprintRepository;
        this.projectRepository = projectRepository;
        this.storyRepository = storyRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @Transactional
    @CacheEvict(value = "sprints", allEntries = true)
    public SprintDto createSprint(CreateSprintRequest request) {
        Project project = projectRepository.findById(request.projectId())
                .orElseThrow(() -> new NotFoundException("Project not found: " + request.projectId()));
        if (sprintRepository.existsByNameAndProjectId(request.name(), request.projectId())) {
            throw new IllegalArgumentException("Sprint name already exists in project: " + request.name());
        }
        validateDates(request.startDate(), request.endDate());

        User user = userRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new NotFoundException("User not found"));

        Sprint sprint = new Sprint();
        sprint.setName(clean(request.name(), basic()));
        sprint.setStartDate(request.startDate());
        sprint.setEndDate(request.endDate());
        sprint.setStatus(SprintStatus.PLANNED);
        sprint.setProject(project);
        sprint.setCreatedBy(user);

        sprint = sprintRepository.save(sprint);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + sprint.getProject().getId() + "/sprints", toDto(sprint));
        return toDto(sprint);
    }

    @Override
    @Transactional
    @CacheEvict(value = "sprints", key = "#id")
    public SprintDto updateSprint(Long id, UpdateSprintRequest request) {
        Sprint sprint = sprintRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sprint not found: " + id));

        if (!request.name().equals(sprint.getName()) &&
                sprintRepository.existsByNameAndProjectId(request.name(), sprint.getProject().getId())) {
            throw new IllegalArgumentException("Sprint name already exists in project: " + request.name());
        }
        validateDates(request.startDate(), request.endDate());

        sprint.setName(clean(request.name(), basic()));
        sprint.setStartDate(request.startDate());
        sprint.setEndDate(request.endDate());

        sprint = sprintRepository.save(sprint);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + sprint.getProject().getId() + "/sprints", toDto(sprint));
        return toDto(sprint);
    }

    @Override
    @Transactional
    @CacheEvict(value = "sprints", key = "#id")
    public void deleteSprint(Long id) {
        Sprint sprint = sprintRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sprint not found: " + id));
        if (sprint.getStatus() == SprintStatus.ACTIVE) {
            throw new InvalidSprintStateException("Cannot delete an active sprint");
        }
        sprintRepository.delete(sprint);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + sprint.getProject().getId() + "/sprints", new SprintDto(id, null, null, null, null, null, null, null, null, null, null));
    }

    @Override
    @Cacheable(value = "sprints", key = "#id")
    public SprintDto getSprintById(Long id) {
        Sprint sprint = sprintRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sprint not found: " + id));
        return toDto(sprint);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<SprintDto> listSprints(Long projectId, int page, int size, String sort) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(parseSort(sort)));
        Page<Sprint> sprints = sprintRepository.findByProjectId(projectId, pageable);
        List<SprintDto> dtos = sprints.getContent().stream().map(this::toDto).toList();
        return new PagedResponse<>(
                dtos,
                sprints.getNumber(),
                sprints.getSize(),
                sprints.getTotalElements(),
                sprints.getTotalPages()
        );
    }

    @Override
    @Transactional
    @CacheEvict(value = "sprints", key = "#id")
    public SprintDto startSprint(Long id) {
        Sprint sprint = sprintRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sprint not found: " + id));
        if (sprint.getStatus() != SprintStatus.PLANNED) {
            throw new InvalidSprintStateException("Sprint is not in PLANNED state");
        }
        if (sprint.getStartDate() == null || sprint.getEndDate() == null) {
            throw new InvalidSprintStateException("Start and end dates are required to start sprint");
        }
        if (sprintRepository.existsByProjectIdAndStatusAndIdNot(
                sprint.getProject().getId(), SprintStatus.ACTIVE, id)) {
            throw new InvalidSprintStateException("Another sprint is already active in project");
        }

        sprint.setStatus(SprintStatus.ACTIVE);
        sprint.setStartDate(LocalDate.now());
        sprint = sprintRepository.save(sprint);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + sprint.getProject().getId() + "/sprints", toDto(sprint));
        return toDto(sprint);
    }

    @Override
    @Transactional
    @CacheEvict(value = "sprints", key = "#id")
    public SprintDto completeSprint(Long id) {
        Sprint sprint = sprintRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sprint not found: " + id));
        if (sprint.getStatus() != SprintStatus.ACTIVE) {
            throw new InvalidSprintStateException("Sprint is not in ACTIVE state");
        }

        sprint.setStatus(SprintStatus.COMPLETED);
        sprint.setEndDate(LocalDate.now());
        sprint = sprintRepository.save(sprint);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + sprint.getProject().getId() + "/sprints", toDto(sprint));
        return toDto(sprint);
    }

    @Override
    @Transactional
    @CacheEvict(value = "sprints", key = "#sprintId")
    public SprintDto addStoryToSprint(Long sprintId, Long storyId) {
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new NotFoundException("Sprint not found: " + sprintId));
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new NotFoundException("Story not found: " + storyId));
        if (sprint.getProject().getId() != story.getEpic().getProject().getId()) {
            throw new IllegalArgumentException("Story and sprint belong to different projects");
        }
        if (sprintRepository.existsByStoriesContainingAndStatusAndIdNot(
                story, SprintStatus.ACTIVE, sprintId)) {
            throw new InvalidSprintStateException("Story is already in another active sprint");
        }

        sprint.getStories().add(story);
        sprint = sprintRepository.save(sprint);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + sprint.getProject().getId() + "/sprints", toDto(sprint));
        return toDto(sprint);
    }

    @Override
    @Transactional
    @CacheEvict(value = "sprints", key = "#sprintId")
    public SprintDto addTaskToSprint(Long sprintId, Long taskId) {
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new NotFoundException("Sprint not found: " + sprintId));
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found: " + taskId));
        if (sprint.getProject().getId() != task.getStory().getEpic().getProject().getId()) {
            throw new IllegalArgumentException("Task and sprint belong to different projects");
        }
        if (sprintRepository.existsByTasksContainingAndStatusAndIdNot(
                task, SprintStatus.ACTIVE, sprintId)) {
            throw new InvalidSprintStateException("Task is already in another active sprint");
        }

        sprint.getTasks().add(task);
        sprint = sprintRepository.save(sprint);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + sprint.getProject().getId() + "/sprints", toDto(sprint));
        return toDto(sprint);
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null) {
            if (startDate.isAfter(endDate)) {
                throw new IllegalArgumentException("Start date must be before or equal to end date");
            }
            if (startDate.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Start date cannot be in the past");
            }
        }
    }

    private SprintDto toDto(Sprint sprint) {
        return new SprintDto(
                sprint.getId(),
                sprint.getName(),
                sprint.getStartDate(),
                sprint.getEndDate(),
                sprint.getStatus().name(),
                sprint.getProject().getId(),
                sprint.getStories().stream().map(Story::getId).collect(Collectors.toSet()),
                sprint.getTasks().stream().map(Task::getId).collect(Collectors.toSet()),
                sprint.getCreatedBy().getId(),
                sprint.getCreatedAt(),
                sprint.getUpdatedAt()
        );
    }

    private Sort parseSort(String sort) {
        if (sort != null && sort.contains(",")) {
            String[] parts = sort.split(",");
            String field = parts[0];
            Sort.Direction direction = parts[1].equalsIgnoreCase("desc") ?
                    Sort.Direction.DESC : Sort.Direction.ASC;
            return Sort.by(direction, field);
        }
        return Sort.by(Sort.Direction.ASC, "id");
    }
}