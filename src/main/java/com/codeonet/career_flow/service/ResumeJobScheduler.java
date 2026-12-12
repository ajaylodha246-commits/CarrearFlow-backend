package com.codeonet.career_flow.service;

import com.codeonet.career_flow.entity.ResumeAnalysis;
import com.codeonet.career_flow.repository.ResumeAnalysisRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ResumeJobScheduler {

    private final ResumeAnalysisRepository analysisRepository;
    private final ResumeJobSearchService resumeJobSearchService;

    public ResumeJobScheduler(
            ResumeAnalysisRepository analysisRepository,
            ResumeJobSearchService resumeJobSearchService) {

        this.analysisRepository = analysisRepository;
        this.resumeJobSearchService = resumeJobSearchService;
    }

    // Execute after 1 minute of application startup,
    // then wait 24 hours after each execution finishes.
    @Scheduled(
            fixedDelayString = "PT24H",
            initialDelayString = "PT1M"
    )
    public void automaticallySearchJobs() {

        System.out.println(
                "========== JOB SCHEDULER STARTED =========="
        );

        // 1. Get all analyzed resumes
        List<ResumeAnalysis> analyses =
                analysisRepository.findAll();

        // 2. Process every resume
        for (ResumeAnalysis analysis : analyses) {

            try {

                Long resumeId =
                        analysis.getResume().getId();

                System.out.println(
                        "Searching jobs for Resume ID: " + resumeId
                );

                // 3. Search jobs for this resume
                resumeJobSearchService.searchJobsByResume(
                        resumeId
                );

                System.out.println(
                        "Completed Resume ID: " + resumeId
                );

            } catch (Exception e) {

                System.err.println(
                        "Job search failed: " + e.getMessage()
                );
            }
        }

        System.out.println(
                "========== JOB SCHEDULER COMPLETED =========="
        );
    }
}