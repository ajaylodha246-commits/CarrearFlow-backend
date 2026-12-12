
package com.codeonet.career_flow.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(
        name = "resume_job_recommendations",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"resume_id", "job_id"}
                )
        }
)
public class ResumeJobRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Connect with Resume
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    // Connect with Job
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    // Tavily relevance score for this recommendation
    private Double matchScore;

    private LocalDateTime recommendedAt;

    @PrePersist
    public void onCreate() {
        recommendedAt = LocalDateTime.now();
    }
}
