package com.example.backend.service.impl;

import com.example.backend.dto.request.CreateProjectRequest;
import com.example.backend.dto.request.UpdateProjectRequest;
import com.example.backend.dto.response.ProjectDto;
import com.example.backend.exception.NotFoundException;
import com.example.backend.model.*;
import com.example.backend.repository.*;
import com.example.backend.security.services.UserDetailsImpl;
import com.example.backend.service.ProjectService;
import com.example.backend.spec.ProjectSpecifications;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepo;
    private final UserRepository userRepo;
    private final ClientRepository clientRepo;
    private final CountryRepository countryRepo;
    private final CityRepository cityRepo;

    public ProjectServiceImpl(ProjectRepository projectRepo,
                              UserRepository userRepo,
                              ClientRepository clientRepo,
                              CountryRepository countryRepo,
                              CityRepository cityRepo) {
        this.projectRepo = projectRepo;
        this.userRepo = userRepo;
        this.clientRepo = clientRepo;
        this.countryRepo = countryRepo;
        this.cityRepo = cityRepo;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        return userRepo.findById(userDetails.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private String sanitizeInput(String input) {
        if (input == null) return null;
        return Jsoup.clean(input, Safelist.basic());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"projects", "projectPages"}, allEntries = true)
    public ProjectDto createProject(CreateProjectRequest req) {
        if (projectRepo.existsByNameAndClientId(req.name(), req.clientId())) {
            throw new IllegalArgumentException("Project name already exists for this client");
        }
        Project p = new Project();
        p.setCreatedBy(getCurrentUser());
        applyFields(p, req.name(), req.startDate(), req.endDate(), req.durationDays(),
                req.approxValue(), req.narrativeDescription(), req.actualServicesDescription(),
                req.clientId(), req.countryId(), req.cityId(), req.consultantName(),
                req.teamMemberIds());
        projectRepo.save(p);
        return toDto(p);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"projects", "projectPages"}, allEntries = true)
    public ProjectDto updateProject(Long id, UpdateProjectRequest req) {
        Project p = projectRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Project not found: " + id));
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!p.getCreatedBy().getId().equals(userDetails.getId()) &&
                !userDetails.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            throw new SecurityException("Only the project creator or admin can update this project");
        }
        if (!p.getName().equals(req.name()) || !p.getClient().getId().equals(req.clientId())) {
            if (projectRepo.existsByNameAndClientId(req.name(), req.clientId())) {
                throw new IllegalArgumentException("Project name already exists for this client");
            }
        }
        applyFields(p, req.name(), req.startDate(), req.endDate(), req.durationDays(),
                req.approxValue(), req.narrativeDescription(), req.actualServicesDescription(),
                req.clientId(), req.countryId(), req.cityId(), req.consultantName(),
                req.teamMemberIds());
        projectRepo.save(p);
        return toDto(p);
    }

    private void applyFields(Project p, String name, LocalDate start, LocalDate end, Integer duration,
                             BigDecimal approxValue, String narrative, String actualServices,
                             Long clientId, Long countryId, Long cityId, String consultantName,
                             Set<Long> teamIds) {
        p.setName(name);
        p.setStartDate(start);
        p.setEndDate(end);
        p.setDurationDays(duration);
        p.setApproxValue(approxValue);
        p.setNarrativeDescription(sanitizeInput(narrative));
        p.setActualServicesDescription(sanitizeInput(actualServices));
        p.setConsultantName(consultantName);

        p.setClient(clientRepo.findById(clientId)
                .orElseThrow(() -> new NotFoundException("Client not found: " + clientId)));
        p.setCountry(countryRepo.findById(countryId)
                .orElseThrow(() -> new NotFoundException("Country not found: " + countryId)));
        p.setCity(cityRepo.findById(cityId)
                .orElseThrow(() -> new NotFoundException("City not found: " + cityId)));

        p.getTeamMembers().clear();
        Set<User> teamMembers = new HashSet<>();
        teamMembers.add(p.getCreatedBy());
        if (teamIds != null && !teamIds.isEmpty()) {
            for (Long uid : teamIds) {
                User u = userRepo.findById(uid)
                        .orElseThrow(() -> new NotFoundException("User (team member) not found: " + uid));
                teamMembers.add(u);
            }
        }
        p.setTeamMembers(teamMembers);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"projects", "projectPages"}, allEntries = true)
    public void deleteProject(Long id) {
        Project p = projectRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Project not found: " + id));
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!p.getCreatedBy().getId().equals(userDetails.getId()) &&
                !userDetails.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            throw new SecurityException("Only the project creator or admin can delete this project");
        }
        projectRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("projects")
    public ProjectDto getProjectById(Long id) {
        Project p = projectRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Project not found: " + id));
        return toDto(p);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("projectPages")
    public Page<ProjectDto> listProjects(
            Pageable pageable,
            String searchTerm,
            String name,
            Integer durationDays,
            LocalDate startDateAfter,
            LocalDate startDateBefore,
            LocalDate endDateAfter,
            LocalDate endDateBefore,
            BigDecimal minBudget,
            BigDecimal maxBudget,
            Long countryId,
            Long cityId,
            Long clientId,
            String clientName,
            List<Long> teamMemberIds) {

        Specification<Project> spec = Specification.where(null);
        if (searchTerm != null && !searchTerm.isEmpty()) {
            spec = spec.and(ProjectSpecifications.textSearch(searchTerm));
        }
        if (name != null && !name.isEmpty()) {
            spec = spec.and(ProjectSpecifications.hasName(name));
        }
        if (durationDays != null) {
            spec = spec.and(ProjectSpecifications.hasDuration(durationDays));
        }
        if (startDateAfter != null) {
            spec = spec.and(ProjectSpecifications.hasStartDate(startDateAfter));
        }
        if (startDateBefore != null) {
            spec = spec.and(ProjectSpecifications.hasStartDateBefore(startDateBefore));
        }
        if (endDateAfter != null) {
            spec = spec.and(ProjectSpecifications.hasEndDateAfter(endDateAfter));
        }
        if (endDateBefore != null) {
            spec = spec.and(ProjectSpecifications.hasEndDateBefore(endDateBefore));
        }
        if (minBudget != null) {
            spec = spec.and(ProjectSpecifications.hasBudgetGreaterThanOrEqual(minBudget));
        }
        if (maxBudget != null) {
            spec = spec.and(ProjectSpecifications.hasBudgetLessThanOrEqual(maxBudget));
        }
        if (countryId != null) {
            spec = spec.and(ProjectSpecifications.hasCountryId(countryId));
        }
        if (cityId != null) {
            spec = spec.and(ProjectSpecifications.hasCityId(cityId));
        }
        if (clientId != null) {
            spec = spec.and(ProjectSpecifications.hasClientId(clientId));
        }
        if (clientName != null && !clientName.isEmpty()) {
            spec = spec.and(ProjectSpecifications.hasClientName(clientName));
        }
        if (!CollectionUtils.isEmpty(teamMemberIds)) {
            spec = spec.and(ProjectSpecifications.hasTeamMemberIds(teamMemberIds));
        }

        return projectRepo.findAll(spec, pageable).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("projectPages")
    public Page<ProjectDto> listMyProjects(Pageable pageable) {
        User currentUser = getCurrentUser();
        Specification<Project> spec = Specification.where(ProjectSpecifications.hasCreatedBy(currentUser.getId()));
        return projectRepo.findAll(spec, pageable).map(this::toDto);
    }

    private ProjectDto toDto(Project p) {
        Long clientIdValue = (p.getClient() != null) ? p.getClient().getId() : null;
        String clientNameValue = (p.getClient() != null) ? p.getClient().getName() : null;
        Long countryIdValue = (p.getCountry() != null) ? p.getCountry().getId() : null;
        String countryNameValue = (p.getCountry() != null) ? p.getCountry().getName() : null;
        Long cityIdValue = (p.getCity() != null) ? p.getCity().getId() : null;
        String cityNameValue = (p.getCity() != null) ? p.getCity().getName() : null;
        Long createdById = (p.getCreatedBy() != null) ? p.getCreatedBy().getId() : null;

        List<Long> teamMemberIds = p.getTeamMembers().stream()
                .map(User::getId)
                .collect(Collectors.toList());

        return new ProjectDto(
                p.getId(),
                p.getName(),
                p.getStartDate(),
                p.getEndDate(),
                p.getDurationDays(),
                p.getApproxValue(),
                p.getNarrativeDescription(),
                p.getActualServicesDescription(),
                clientIdValue,
                clientNameValue,
                countryIdValue,
                countryNameValue,
                cityIdValue,
                cityNameValue,
                p.getConsultantName(),
                teamMemberIds,
                createdById,
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}