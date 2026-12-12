package com.codeonet.career_flow.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String jobTitle;

    @Column(unique = true, length = 1000)
    private String jobUrl;

    @Column(columnDefinition = "TEXT")
    private String jobDescription;

    private String source;

    private String searchQuery;

    private Double relevanceScore;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

}