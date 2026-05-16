package com.example.backend.repository;

import com.example.backend.model.Project;
import com.example.backend.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {
    @EntityGraph(value = "Project.full")
    Optional<Project> findById(Long id);

    List<Project> findByCreatedBy(User createdBy);
    List<Project> findByTeamMembersContaining(User user);
    boolean existsByClientId(Long clientId);
    boolean existsByCountryId(Long countryId);
    boolean existsByCityId(Long cityId);
    boolean existsByNameAndClientId(String name, Long clientId);
}