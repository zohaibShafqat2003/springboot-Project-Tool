package com.example.backend.repository;

import com.example.backend.model.Sprint;
import com.example.backend.model.SprintStatus;
import com.example.backend.model.Story;
import com.example.backend.model.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SprintRepository extends JpaRepository<Sprint, Long>, JpaSpecificationExecutor<Sprint> {
    List<Sprint> findByProjectId(Long projectId);
    boolean existsByNameAndProjectId(String name, Long projectId);
    @EntityGraph(attributePaths = {"project", "createdBy", "stories", "tasks"})
    Optional<Sprint> findById(Long id);

    boolean existsByTasksContainingAndStatusAndIdNot(Task task, SprintStatus sprintStatus, Long sprintId);


    Page<Sprint> findByProjectId(Long projectId, Pageable pageable);

    boolean existsByStoriesContainingAndStatusAndIdNot(Story story, SprintStatus sprintStatus, Long sprintId);

    boolean existsByProjectIdAndStatus(Long projectId, SprintStatus status);
    boolean existsByProjectIdAndStatusAndIdNot(Long projectId, SprintStatus status, Long id);
    boolean existsByStoriesContainingAndStatusAndIdNot(Story story, SprintStatus status, Long id);
    boolean existsByTasksContainingAndStatusAndIdNot(Task task, SprintStatus status, Long id);
}