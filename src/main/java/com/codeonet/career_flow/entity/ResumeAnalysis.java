
package com.codeonet.career_flow.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "resume_analysis")
@Getter
@Setter
public class ResumeAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", unique = true)
    private Resume resume;

    private String candidateName;

    @ElementCollection
    @CollectionTable(
            name = "analysis_skills",
            joinColumns = @JoinColumn(name = "analysis_id")
    )
    @Column(name = "skill")
    private List<String> skills = new ArrayList<>();

    private Double experienceYears;

    @Column(columnDefinition = "TEXT")
    private String experienceSummary;

    @Column(columnDefinition = "TEXT")
    private String education;

    @ElementCollection
    @CollectionTable(
            name = "analysis_preferred_roles",
            joinColumns = @JoinColumn(name = "analysis_id")
    )
    @Column(name = "role_name")
    private List<String> preferredRoles = new ArrayList<>();

    private String location;

    @Column(columnDefinition = "TEXT")
    private String professionalSummary;

    private LocalDateTime analyzedAt;

    @PrePersist
    public void onCreate() {
        analyzedAt = LocalDateTime.now();
    }
}
