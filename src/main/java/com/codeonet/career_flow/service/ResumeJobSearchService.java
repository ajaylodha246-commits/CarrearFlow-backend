
package com.codeonet.career_flow.service;

import com.codeonet.career_flow.entity.Job;
import com.codeonet.career_flow.entity.ResumeAnalysis;
import com.codeonet.career_flow.entity.ResumeJobRecommendation;

import com.codeonet.career_flow.repository.ResumeAnalysisRepository;
import com.codeonet.career_flow.repository.ResumeJobRecommendationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ResumeJobSearchService {

    private final ResumeAnalysisRepository analysisRepository;
    private final ResumeJobRecommendationRepository recommendationRepository;
    private final JobService jobService;

    public ResumeJobSearchService(
            ResumeAnalysisRepository analysisRepository,
            ResumeJobRecommendationRepository recommendationRepository,
            JobService jobService) {

        this.analysisRepository = analysisRepository;
        this.recommendationRepository = recommendationRepository;
        this.jobService = jobService;
    }

    @Transactional
    public List<Job> searchJobsByResume(Long resumeId) {

        // 1. Find resume analysis
        ResumeAnalysis analysis =
                analysisRepository.findByResume_Id(resumeId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Resume analysis not found"));

        List<String> roles = analysis.getPreferredRoles();
        List<String> skills = analysis.getSkills();

        String location = analysis.getLocation();

        Double experience = analysis.getExperienceYears();

        // 2. Generate search queries
        Set<String> queries = new LinkedHashSet<>();

        String experienceLevel =
                experience == null || experience < 1
                        ? "fresher entry level"
                        : experience < 3
                        ? "junior"
                        : "experienced";

        if (roles != null) {
            for (String role : roles) {

                if (role != null && !role.isBlank()) {

                    queries.add(
                            role + " " +
                                    experienceLevel +
                                    " jobs " + safeLocation(location)
                    );
                }
            }
        }

        if (skills != null && !skills.isEmpty()) {

            String skillQuery = String.join(
                    " ",
                    skills.subList(
                            0,
                            Math.min(3, skills.size())
                    )
            );

            queries.add(
                    skillQuery + " developer jobs " +
                            safeLocation(location)
            );
        }

        // 3. Search and collect jobs
        List<Job> allJobs = new ArrayList<>();

        Set<Long> processedJobIds = new HashSet<>();

        for (String query : queries) {

            List<Job> jobs =
                    jobService.searchAndSaveJobs(query);

            for (Job job : jobs) {

                // Avoid duplicate job processing
                if (!processedJobIds.add(job.getId())) {
                    continue;
                }

                // 4. Check whether recommendation exists
                boolean alreadyRecommended =
                        recommendationRepository
                                .existsByResume_IdAndJob_Id(
                                        resumeId,
                                        job.getId()
                                );

                if (!alreadyRecommended) {

                    ResumeJobRecommendation recommendation =
                            new ResumeJobRecommendation();

                    recommendation.setResume(analysis.getResume());
                    recommendation.setJob(job);
                    recommendation.setMatchScore(
                            job.getRelevanceScore()
                    );

                    recommendationRepository.save(recommendation);
                }

                allJobs.add(job);
            }
        }

        return allJobs;
    }

    private String safeLocation(String location) {

        return location == null || location.isBlank()
                ? "India"
                : location;
    }

    @Transactional(readOnly = true)
    public List<Job> getRecommendedJobs(Long resumeId) {

        // Find recommendations for this resume
        List<ResumeJobRecommendation> recommendations =
                recommendationRepository.findByResume_Id(resumeId);

        // Extract jobs from recommendations
        List<Job> jobs = new ArrayList<>();

        for (ResumeJobRecommendation recommendation : recommendations) {

            jobs.add(recommendation.getJob());
        }

        return jobs;
    }
}
