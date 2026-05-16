package com.example.backend.controller;

import com.example.backend.dto.response.PagedResponse;
import com.example.backend.dto.response.ProjectDto;
import com.example.backend.dto.request.CreateProjectRequest;
import com.example.backend.dto.request.UpdateProjectRequest;
import com.example.backend.service.ProjectService;
import io.github.bucket4j.Bucket;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@CrossOrigin(origins = "http://localhost:5174", maxAge = 3600)
@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;
    private final Bucket bucket;

    private static final Set<String> VALID_SORT_FIELDS = Set.of(
            "id", "name", "startDate", "endDate", "durationDays", "approxValue", "consultantName"
    );

    public ProjectController(ProjectService projectService, Bucket rateLimitBucket) {
        this.projectService = projectService;
        this.bucket = rateLimitBucket;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ProjectDto> create(@Valid @RequestBody CreateProjectRequest req) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        ProjectDto dto = projectService.createProject(req);
        return ResponseEntity.status(201).body(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ProjectDto> update(@PathVariable Long id, @Valid @RequestBody UpdateProjectRequest req) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        ProjectDto dto = projectService.updateProject(id, req);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ProjectDto> getById(@PathVariable Long id) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        ProjectDto dto = projectService.getProjectById(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<PagedResponse<ProjectDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String sort,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer durationDays,
            @RequestParam(required = false) String startDateAfter,
            @RequestParam(required = false) String startDateBefore,
            @RequestParam(required = false) String endDateAfter,
            @RequestParam(required = false) String endDateBefore,
            @RequestParam(required = false) Double minBudget,
            @RequestParam(required = false) Double maxBudget,
            @RequestParam(required = false) Long countryId,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) String clientName,
            @RequestParam(required = false) List<Long> teamMemberIds) {

        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }

        // Parse the sort parameter (e.g., "id,asc" or "name,desc")
        Sort sortable;
        String[] sortParts = sort.split(",");
        String property = sortParts.length > 0 ? sortParts[0] : "id";
        if (!VALID_SORT_FIELDS.contains(property)) {
            throw new IllegalArgumentException("Invalid sort field: " + property);
        }
        Sort.Direction direction = (sortParts.length > 1 && sortParts[1].equalsIgnoreCase("desc"))
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        sortable = Sort.by(direction, property);

        Pageable pageable = PageRequest.of(page, size, sortable);

        // Convert Double parameters to BigDecimal for service layer
        BigDecimal minBudgetBD = minBudget != null ? BigDecimal.valueOf(minBudget) : null;
        BigDecimal maxBudgetBD = maxBudget != null ? BigDecimal.valueOf(maxBudget) : null;

        // Parse date strings to LocalDate (assuming format "yyyy-MM-dd")
        LocalDate startAfter = startDateAfter != null ? LocalDate.parse(startDateAfter) : null;
        LocalDate startBefore = startDateBefore != null ? LocalDate.parse(startDateBefore) : null;
        LocalDate endAfter = endDateAfter != null ? LocalDate.parse(endDateAfter) : null;
        LocalDate endBefore = endDateBefore != null ? LocalDate.parse(endDateBefore) : null;

        Page<ProjectDto> projectsPage = projectService.listProjects(
                pageable, searchTerm, name, durationDays, startAfter, startBefore,
                endAfter, endBefore, minBudgetBD, maxBudgetBD, countryId, cityId,
                clientId, clientName, teamMemberIds
        );

        return ResponseEntity.ok(PagedResponse.fromPage(projectsPage));
    }
}