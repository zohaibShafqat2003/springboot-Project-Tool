package com.example.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(
        name = "projects",
        uniqueConstraints = @UniqueConstraint(columnNames = {"name", "client_id"}),
        indexes = {
                @Index(name = "idx_project_client_id", columnList = "client_id"),
                @Index(name = "idx_project_country_id", columnList = "country_id"),
                @Index(name = "idx_project_city_id", columnList = "city_id"),
                @Index(name = "idx_project_created_by", columnList = "created_by"),
                @Index(name = "idx_project_start_date", columnList = "start_date"),
                @Index(name = "idx_project_end_date", columnList = "end_date"),
                @Index(name = "idx_project_approx_value", columnList = "approx_value")
        }
)
@NamedEntityGraph(
        name = "Project.full",
        attributeNodes = {
                @NamedAttributeNode("client"),
                @NamedAttributeNode("country"),
                @NamedAttributeNode("city"),
                @NamedAttributeNode("createdBy"),
                @NamedAttributeNode("teamMembers")
        }
)
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Size(min = 1, max = 255)
    private String name;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private Integer durationDays;

    @Column(nullable = false)
    @DecimalMin("0.0")
    private BigDecimal approxValue;

    @Column(length = 2000)
    @Size(max = 2000)
    private String narrativeDescription;

    @Column(length = 2000)
    @Size(max = 2000)
    private String actualServicesDescription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "city_id", nullable = false)
    private City city;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    private String consultantName;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "project_team",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"),
            indexes = {
                    @Index(name = "idx_project_team_project_id", columnList = "project_id"),
                    @Index(name = "idx_project_team_user_id", columnList = "user_id")
            }
    )
    @BatchSize(size = 50)
    private Set<User> teamMembers = new HashSet<>();

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Version
    private Long version;

    public Project() {}

    public void validateDuration() {
        long calculatedDays = ChronoUnit.DAYS.between(startDate, endDate);
        if (durationDays != calculatedDays) {
            throw new IllegalStateException("DurationDays must match the period between startDate and endDate");
        }
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        validateDuration();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        validateDuration();
    }

    // Getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public Integer getDurationDays() { return durationDays; }
    public void setDurationDays(Integer durationDays) { this.durationDays = durationDays; }
    public BigDecimal getApproxValue() { return approxValue; }
    public void setApproxValue(BigDecimal approxValue) { this.approxValue = approxValue; }
    public String getNarrativeDescription() { return narrativeDescription; }
    public void setNarrativeDescription(String narrativeDescription) { this.narrativeDescription = narrativeDescription; }
    public String getActualServicesDescription() { return actualServicesDescription; }
    public void setActualServicesDescription(String actualServicesDescription) { this.actualServicesDescription = actualServicesDescription; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Country getCountry() { return country; }
    public void setCountry(Country country) { this.country = country; }
    public City getCity() { return city; }
    public void setCity(City city) { this.city = city; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public String getConsultantName() { return consultantName; }
    public void setConsultantName(String consultantName) { this.consultantName = consultantName; }
    public Set<User> getTeamMembers() { return teamMembers; }
    public void setTeamMembers(Set<User> teamMembers) { this.teamMembers = teamMembers; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Project)) return false;
        Project other = (Project) o;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}