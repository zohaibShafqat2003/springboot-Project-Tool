package com.example.backend.repository;

import com.example.backend.model.Task;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
    List<Task> findByStoryId(Long storyId);
    List<Task> findByProjectId(Long projectId);
    List<Task> findByAssigneeId(Long assigneeId);
    boolean existsByNameAndStoryId(String name, Long storyId);
    @EntityGraph(attributePaths = {"story", "assignee", "createdBy"})
    Optional<Task> findById(Long id);
}