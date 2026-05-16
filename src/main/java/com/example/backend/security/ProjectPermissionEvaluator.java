package com.example.backend.security;

import com.example.backend.model.Project;
import com.example.backend.model.User;
import com.example.backend.repository.ProjectRepository;
import com.example.backend.security.services.UserDetailsImpl;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.io.Serializable;

@Component
public class ProjectPermissionEvaluator implements PermissionEvaluator {

    private final ProjectRepository projectRepository;

    public ProjectPermissionEvaluator(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        return false;
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        if (!targetType.equals("Project") || !(targetId instanceof Long) || !(permission instanceof String)) {
            return false;
        }
        return hasProjectPermission(authentication, (Long) targetId, (String) permission);
    }

    public boolean hasProjectPermission(Authentication authentication, Long projectId, String permission) {
        if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            return true;
        }
        Long userId = getUserId(authentication);
        Project project = projectRepository.findById(projectId).orElse(null);
        if (project == null) {
            return false;
        }
        User user = project.getCreatedBy();
        if (user.getId().equals(userId)) {
            return true;
        }
        if (permission.equals("write")) {
            return project.getTeamMembers().stream().anyMatch(member -> member.getId().equals(userId));
        }
        return false;
    }

    private Long getUserId(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return userDetails.getId();
    }
}