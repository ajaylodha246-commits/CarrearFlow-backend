
package com.codeonet.career_flow.repository;

import com.codeonet.career_flow.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long> {

    boolean existsByJobUrl(String jobUrl);

    Optional<Job> findByJobUrl(String jobUrl);

}
