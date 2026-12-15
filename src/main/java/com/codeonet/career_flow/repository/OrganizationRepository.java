
package com.codeonet.career_flow.repository;

import com.codeonet.career_flow.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    Optional<Organization> findByUser_Id(Long userId);

    boolean existsByOfficialEmail(String officialEmail);
}
