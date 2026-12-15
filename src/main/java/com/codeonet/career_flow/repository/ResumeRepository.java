
package com.codeonet.career_flow.repository;
import java.util.Optional;
import com.codeonet.career_flow.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

    // Find all resumes uploaded by an individual
    List<Resume> findByOwnerUser_Id(Long userId);

    // Find all resumes belonging to an organization
    List<Resume> findByOrganization_Id(Long organizationId);

    // Check whether a resume belongs to an individual
    boolean existsByIdAndOwnerUser_Id(Long resumeId, Long userId);

    // Check whether a resume belongs to an organization
    boolean existsByIdAndOrganization_Id(
            Long resumeId,
            Long organizationId
    );

    Optional<Resume> findByIdAndOwnerUser_Id(
            Long resumeId,
            Long userId
    );

    Optional<Resume> findByIdAndOrganization_Id(
            Long resumeId,
            Long organizationId
    );
}
