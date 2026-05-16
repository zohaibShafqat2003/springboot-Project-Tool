package com.example.backend.repository;

import com.example.backend.model.Story;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoryRepository extends JpaRepository<Story, Long>, JpaSpecificationExecutor<Story> {
    List<Story> findByEpicId(Long epicId);
    List<Story> findByProjectId(Long projectId);
    boolean existsByNameAndEpicId(String name, Long epicId);
    @EntityGraph(attributePaths = {"epic", "assignee", "createdBy"})
    Optional<Story> findById(Long id);

    Page<Story> findByProjectId(Long projectId, Pageable pageable);

    Page<Story> findByEpicId(Long epicId, Pageable pageable);
}