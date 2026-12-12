
package com.codeonet.career_flow.repository;

import com.codeonet.career_flow.entity.ResumeAnalysis;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResumeAnalysisRepository
        extends JpaRepository<ResumeAnalysis, Long> {

    Optional<ResumeAnalysis> findByResume_Id(Long resumeId);

}
