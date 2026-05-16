package com.example.backend.service.impl;

import com.example.backend.dto.request.CreateStoryRequest;
import com.example.backend.dto.request.UpdateStoryRequest;
import com.example.backend.dto.response.PagedResponse;
import com.example.backend.dto.response.StoryDto;
import com.example.backend.exception.NotFoundException;
import com.example.backend.model.Story;
import com.example.backend.model.TaskPriority;
import com.example.backend.model.TaskStatus;
import com.example.backend.model.Epic;
import com.example.backend.model.User;
import com.example.backend.repository.StoryRepository;
import com.example.backend.repository.EpicRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.StoryService;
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

import static org.jsoup.Jsoup.clean;
import static org.jsoup.safety.Safelist.basic;

import java.util.List;

@Service
public class StoryServiceImpl implements StoryService {

    private final StoryRepository storyRepository;
    private final EpicRepository epicRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public StoryServiceImpl(
            StoryRepository storyRepository,
            EpicRepository epicRepository,
            UserRepository userRepository,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.storyRepository = storyRepository;
        this.epicRepository = epicRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @Transactional
    @CacheEvict(value = "stories", allEntries = true)
    public StoryDto createStory(CreateStoryRequest request) {
        Epic epic = epicRepository.findById(request.epicId())
                .orElseThrow(() -> new NotFoundException("Epic not found: " + request.epicId()));
        if (storyRepository.existsByNameAndEpicId(request.name(), request.epicId())) {
            throw new IllegalArgumentException("Story name already exists in epic: " + request.name());
        }

        User user = userRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new NotFoundException("User not found"));
        User assignee = request.assigneeId() != null ?
                userRepository.findById(request.assigneeId())
                        .orElseThrow(() -> new NotFoundException("Assignee not found: " + request.assigneeId())) :
                null;

        Story story = new Story();
        story.setName(clean(request.name(), basic()));
        story.setDescription(request.description() != null ? clean(request.description(), basic()) : null);
        try {
            story.setStatus(request.status() != null ? TaskStatus.valueOf(request.status()) : TaskStatus.TODO);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + request.status());
        }
        try {
            story.setPriority(request.priority() != null ? TaskPriority.valueOf(request.priority()) : null);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid priority: " + request.priority());
        }
        story.setEpic(epic);
        story.setAssignee(assignee);
        story.setCreatedBy(user);

        story = storyRepository.save(story);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + epic.getProject().getId() + "/stories", toDto(story));
        return toDto(story);
    }

    @Override
    @Transactional
    @CacheEvict(value = "stories", key = "#id")
    public StoryDto updateStory(Long id, UpdateStoryRequest request) {
        Story story = storyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Story not found: " + id));

        if (!request.name().equals(story.getName()) &&
                storyRepository.existsByNameAndEpicId(request.name(), story.getEpic().getId())) {
            throw new IllegalArgumentException("Story name already exists in epic: " + request.name());
        }

        story.setName(clean(request.name(), basic()));
        story.setDescription(request.description() != null ? clean(request.description(), basic()) : null);
        try {
            story.setStatus(request.status() != null ? TaskStatus.valueOf(request.status()) : story.getStatus());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + request.status());
        }
        try {
            story.setPriority(request.priority() != null ? TaskPriority.valueOf(request.priority()) : null);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid priority: " + request.priority());
        }

        if (request.assigneeId() != null) {
            User assignee = userRepository.findById(request.assigneeId())
                    .orElseThrow(() -> new NotFoundException("Assignee not found: " + request.assigneeId()));
            story.setAssignee(assignee);
        } else {
            story.setAssignee(null);
        }

        story = storyRepository.save(story);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + story.getEpic().getProject().getId() + "/stories", toDto(story));
        return toDto(story);
    }

    @Override
    @Transactional
    @CacheEvict(value = "stories", key = "#id")
    public void deleteStory(Long id) {
        Story story = storyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Story not found: " + id));
        Long projectId = story.getEpic().getProject().getId();
        storyRepository.delete(story);
        messagingTemplate.convertAndSend(
                "/topic/projects/" + projectId + "/stories",
                new StoryDto(id, null, null, null, null, null, null, null, null, null));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "stories", key = "#id")
    public StoryDto getStoryById(Long id) {
        Story story = storyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Story not found: " + id));
        return toDto(story);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<StoryDto> listStories(Long epicId, Long projectId, int page, int size, String sort) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(parseSort(sort)));
        Page<Story> stories;
        if (epicId != null) {
            stories = storyRepository.findByEpicId(epicId, pageable);
        } else if (projectId != null) {
            stories = storyRepository.findAll(Specification.where((root, query, cb) ->
                    cb.equal(root.get("epic").get("project").get("id"), projectId)), pageable);
        } else {
            stories = storyRepository.findAll(pageable);
        }
        List<StoryDto> dtos = stories.getContent().stream().map(this::toDto).toList();
        return new PagedResponse<>(
                dtos,
                stories.getNumber(),
                stories.getSize(),
                stories.getTotalElements(),
                stories.getTotalPages()
        );
    }

    private StoryDto toDto(Story story) {
        return new StoryDto(
                story.getId(),
                story.getName(),
                story.getDescription(),
                story.getStatus().name(),
                story.getPriority() != null ? story.getPriority().name() : null,
                story.getEpic().getId(),
                story.getAssignee() != null ? story.getAssignee().getId() : null,
                story.getCreatedBy().getId(),
                story.getCreatedAt(),
                story.getUpdatedAt()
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