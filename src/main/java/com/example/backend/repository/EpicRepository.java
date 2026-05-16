package com.example.backend.repository;

import com.example.backend.model.Epic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EpicRepository extends JpaRepository<Epic, Long>, JpaSpecificationExecutor<Epic> {

    boolean existsByNameAndProjectId(String name, Long projectId);
    @EntityGraph(attributePaths = {"project", "createdBy"})
    Optional<Epic> findById(Long id);

    Page<Epic> findByProjectId(Long projectId, Pageable pageable);
}