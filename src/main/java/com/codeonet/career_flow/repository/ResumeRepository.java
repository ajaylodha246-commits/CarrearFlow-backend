package com.codeonet.career_flow.repository;

import com.codeonet.career_flow.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeRepository
        extends JpaRepository<Resume, Long> {
}
