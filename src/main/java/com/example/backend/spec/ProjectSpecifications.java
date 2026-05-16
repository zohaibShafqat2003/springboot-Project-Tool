package com.example.backend.spec;

import com.example.backend.model.Client;
import com.example.backend.model.Project;
import com.example.backend.model.Country;
import com.example.backend.model.City;
import com.example.backend.model.User;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ProjectSpecifications {
    private ProjectSpecifications() {}

    public static Specification<Project> textSearch(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            if (searchTerm == null || searchTerm.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            String likePattern = "%" + searchTerm.toLowerCase() + "%";
            Predicate nameMatch = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("name")), likePattern
            );
            Predicate narrativeMatch = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("narrativeDescription")), likePattern
            );
            Predicate consultantMatch = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("consultantName")), likePattern
            );
            Predicate actualServicesMatch = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("actualServicesDescription")), likePattern
            );
            Join<Project, Client> clientJoin = root.join("client", JoinType.INNER);
            Predicate clientNameMatch = criteriaBuilder.like(
                    criteriaBuilder.lower(clientJoin.get("name")), likePattern
            );
            return criteriaBuilder.or(
                    nameMatch, narrativeMatch, consultantMatch, actualServicesMatch, clientNameMatch
            );
        };
    }

    public static Specification<Project> hasName(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || name.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("name"), name);
        };
    }

    public static Specification<Project> hasDuration(Integer durationDays) {
        return (root, query, criteriaBuilder) -> {
            if (durationDays == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("durationDays"), durationDays);
        };
    }

    public static Specification<Project> hasStartDate(LocalDate startDate) {
        return (root, query, criteriaBuilder) -> {
            if (startDate == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThanOrEqualTo(root.get("startDate"), startDate);
        };
    }

    public static Specification<Project> hasStartDateBefore(LocalDate startDate) {
        return (root, query, criteriaBuilder) -> {
            if (startDate == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("startDate"), startDate);
        };
    }

    public static Specification<Project> hasEndDateAfter(LocalDate endDate) {
        return (root, query, criteriaBuilder) -> {
            if (endDate == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThanOrEqualTo(root.get("endDate"), endDate);
        };
    }

    public static Specification<Project> hasEndDateBefore(LocalDate endDate) {
        return (root, query, criteriaBuilder) -> {
            if (endDate == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("endDate"), endDate);
        };
    }

    public static Specification<Project> hasBudgetGreaterThanOrEqual(BigDecimal minBudget) {
        return (root, query, criteriaBuilder) -> {
            if (minBudget == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.ge(root.get("approxValue"), minBudget);
        };
    }

    public static Specification<Project> hasBudgetLessThanOrEqual(BigDecimal maxBudget) {
        return (root, query, criteriaBuilder) -> {
            if (maxBudget == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.le(root.get("approxValue"), maxBudget);
        };
    }

    public static Specification<Project> hasCountryId(Long countryId) {
        return (root, query, criteriaBuilder) -> {
            if (countryId == null) {
                return criteriaBuilder.conjunction();
            }
            Join<Project, Country> join = root.join("country", JoinType.INNER);
            return criteriaBuilder.equal(join.get("id"), countryId);
        };
    }

    public static Specification<Project> hasCityId(Long cityId) {
        return (root, query, criteriaBuilder) -> {
            if (cityId == null) {
                return criteriaBuilder.conjunction();
            }
            Join<Project, City> join = root.join("city", JoinType.INNER);
            return criteriaBuilder.equal(join.get("id"), cityId);
        };
    }

    public static Specification<Project> hasClientId(Long clientId) {
        return (root, query, criteriaBuilder) -> {
            if (clientId == null) {
                return criteriaBuilder.conjunction();
            }
            Join<Project, Client> join = root.join("client", JoinType.INNER);
            return criteriaBuilder.equal(join.get("id"), clientId);
        };
    }

    public static Specification<Project> hasClientName(String clientName) {
        return (root, query, criteriaBuilder) -> {
            if (clientName == null || clientName.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            Join<Project, Client> join = root.join("client", JoinType.INNER);
            return criteriaBuilder.equal(join.get("name"), clientName);
        };
    }

    public static Specification<Project> hasTeamMemberId(Long userId) {
        return (root, query, criteriaBuilder) -> {
            if (userId == null) {
                return criteriaBuilder.conjunction();
            }
            query.distinct(true);
            Join<Project, User> join = root.join("teamMembers", JoinType.INNER);
            return criteriaBuilder.equal(join.get("id"), userId);
        };
    }

    public static Specification<Project> hasTeamMemberIds(List<Long> userIds) {
        return (root, query, criteriaBuilder) -> {
            if (CollectionUtils.isEmpty(userIds)) {
                return criteriaBuilder.conjunction();
            }
            query.distinct(true);
            Join<Project, User> join = root.join("teamMembers", JoinType.INNER);
            return join.get("id").in(userIds);
        };
    }

    public static Specification<Project> hasCreatedBy(Long userId) {
        return (root, query, criteriaBuilder) -> {
            if (userId == null) {
                return criteriaBuilder.conjunction();
            }
            Join<Project, User> createdByJoin = root.join("createdBy", JoinType.INNER);
            return criteriaBuilder.equal(createdByJoin.get("id"), userId);
        };
    }
}