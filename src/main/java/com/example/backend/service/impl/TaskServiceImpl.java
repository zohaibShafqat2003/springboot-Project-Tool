package com.example.backend.service;

import com.example.backend.dto.request.CreateTaskRequest;
import com.example.backend.dto.request.TaskFilterRequest;
import com.example.backend.dto.request.UpdateTaskRequest;
import com.example.backend.dto.response.PagedResponse;
import com.example.backend.dto.response.TaskDto;
import com.example.backend.exception.NotFoundException;
import com.example.backend.model.Task;
import com.example.backend.model.TaskPriority;
import com.example.backend.model.TaskStatus;
import com.example.backend.model.Story;
import com.example.backend.model.User;
import com.example.backend.repository.TaskRepository;
import com.example.backend.repository.StoryRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

import static org.jsoup.Jsoup.clean;
import static org.jsoup.safety.Safelist.basic;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final StoryRepository storyRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public TaskServiceImpl(
            TaskRepository taskRepository,
            StoryRepository storyRepository,
            UserRepository userRepository,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.taskRepository = taskRepository;
        this.storyRepository = storyRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @Transactional
    @CacheEvict(value = "tasks", allEntries = true)
    public TaskDto createTask(CreateTaskRequest request) {
        Story story = storyRepository.findById(request.storyId())
                .orElseThrow(() -> new NotFoundException("Story not found: " + request.storyId()));
        if (taskRepository.existsByNameAndStoryId(request.name(), request.storyId())) {
            throw new IllegalArgumentException("Task name already exists in story: " + request.name());
        }

        User user = userRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new NotFoundException("User not found"));
        User assignee = request.assigneeId() != null ?
                userRepository.findById(request.assigneeId())
                        .orElseThrow(() -> new NotFoundException("Assignee not found: " + request.assigneeId())) :
                null;

        Task task = new Task();
        task.setName(clean(request.name(), basic()));
        task.setDescription(request.description() != null ? clean(request.description(), basic()) : null);
        try {
            task.setStatus(request.status() != null ? TaskStatus.valueOf(request.status()) : TaskStatus.TODO);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + request.status());
        }
        try {
            task.setPriority(request.priority() != null ? TaskPriority.valueOf(request.priority()) : null);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid priority: " + request.priority());
        }
        task.setStory(story);
        task.setAssignee(assignee);
        task.setCreatedBy(user);

        task = taskRepository.save(task);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + story.getEpic().getProject().getId() + "/tasks", toDto(task));
        return toDto(task);
    }

    @Override
    @Transactional
    @CacheEvict(value = "tasks", key = "#id")
    public TaskDto updateTask(Long id, UpdateTaskRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found: " + id));

        if (!request.name().equals(task.getName()) &&
                taskRepository.existsByNameAndStoryId(request.name(), task.getStory().getId())) {
            throw new IllegalArgumentException("Task name already exists in story: " + request.name());
        }

        task.setName(clean(request.name(), basic()));
        task.setDescription(request.description() != null ? clean(request.description(), basic()) : null);
        try {
            task.setStatus(request.status() != null ? TaskStatus.valueOf(request.status()) : task.getStatus());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + request.status());
        }
        try {
            task.setPriority(request.priority() != null ? TaskPriority.valueOf(request.priority()) : null);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid priority: " + request.priority());
        }

        if (request.assigneeId() != null) {
            User assignee = userRepository.findById(request.assigneeId())
                    .orElseThrow(() -> new NotFoundException("Assignee not found: " + request.assigneeId()));
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }

        task = taskRepository.save(task);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + task.getStory().getEpic().getProject().getId() + "/tasks", toDto(task));
        return toDto(task);
    }

    @Override
    @Transactional
    @CacheEvict(value = "tasks", key = "#id")
    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found: " + id));
        Long projectId = task.getStory().getEpic().getProject().getId();
        taskRepository.delete(task);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + projectId + "/tasks",
                new TaskDto(id, null, null, null, null, null, null, null, null, null));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "tasks", key = "#id")
    public TaskDto getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found: " + id));
        return toDto(task);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<TaskDto> listTasks(TaskFilterRequest filter) {
        TaskFilterRequest safeFilter = filter.withDefaults();
        Specification<Task> spec = buildSpecification(safeFilter);
        Pageable pageable = PageRequest.of(
                safeFilter.page(), safeFilter.size(), Sort.by(parseSort(safeFilter.sort())));
        Page<Task> tasks = taskRepository.findAll(spec, pageable);
        List<TaskDto> dtos = tasks.getContent().stream().map(this::toDto).toList();
        return new PagedResponse<>(
                dtos,
                tasks.getNumber(),
                tasks.getSize(),
                tasks.getTotalElements(),
                tasks.getTotalPages()
        );
    }

    @Override
    @Transactional
    @CacheEvict(value = "tasks", key = "#id")
    public TaskDto updateTaskStatus(Long id, String status) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found: " + id));
        try {
            task.setStatus(TaskStatus.valueOf(status));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }
        task = taskRepository.save(task);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + task.getStory().getEpic().getProject().getId() + "/tasks", toDto(task));
        return toDto(task);
    }

    private Specification<Task> buildSpecification(TaskFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.projectId() != null) {
                predicates.add(cb.equal(root.get("story").get("epic").get("project").get("id"), filter.projectId()));
            }
            if (filter.epicId() != null) {
                predicates.add(cb.equal(root.get("story").get("epic").get("id"), filter.epicId()));
            }
            if (filter.storyId() != null) {
                predicates.add(cb.equal(root.get("story").get("id"), filter.storyId()));
            }
            if (filter.sprintId() != null) {
                query.distinct(true);
                var sprintJoin = root.join("sprints");
                predicates.add(cb.equal(sprintJoin.get("id"), filter.sprintId()));
            }
            if (filter.assigneeId() != null) {
                predicates.add(cb.equal(root.get("assignee").get("id"), filter.assigneeId()));
            }
            if (filter.status() != null) {
                try {
                    predicates.add(cb.equal(root.get("status"), TaskStatus.valueOf(filter.status())));
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Invalid status: " + filter.status());
                }
            }
            if (filter.priority() != null) {
                try {
                    predicates.add(cb.equal(root.get("priority"), TaskPriority.valueOf(filter.priority())));
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Invalid priority: " + filter.priority());
                }
            }
            if (filter.searchTerm() != null && !filter.searchTerm().isBlank()) {
                String term = "%" + clean(filter.searchTerm(), basic()).toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), term),
                        cb.like(cb.lower(root.get("description")), term)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private TaskDto toDto(Task task) {
        return new TaskDto(
                task.getId(),
                task.getName(),
                task.getDescription(),
                task.getStatus().name(),
                task.getPriority() != null ? task.getPriority().name() : null,
                task.getStory().getId(),
                task.getAssignee() != null ? task.getAssignee().getId() : null,
                task.getCreatedBy().getId(),
                task.getCreatedAt(),
                task.getUpdatedAt()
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