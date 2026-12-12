
package com.codeonet.career_flow.repository;

import com.codeonet.career_flow.entity.ResumeJobRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeJobRecommendationRepository
        extends JpaRepository<ResumeJobRecommendation, Long> {

    boolean existsByResume_IdAndJob_Id(
            Long resumeId,
            Long jobId
    );

    List<ResumeJobRecommendation> findByResume_Id(
            Long resumeId
    );
}
