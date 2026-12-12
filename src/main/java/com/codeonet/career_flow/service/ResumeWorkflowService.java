
package com.codeonet.career_flow.service;

import com.codeonet.career_flow.entity.Resume;
import com.codeonet.career_flow.entity.Job;
import com.codeonet.career_flow.dto.ResumeAnalysisDTO;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class ResumeWorkflowService {

    private final ResumeService resumeService;
    private final ResumeAnalysisService resumeAnalysisService;
    private final ResumeJobSearchService resumeJobSearchService;

    public ResumeWorkflowService(
            ResumeService resumeService,
            ResumeAnalysisService resumeAnalysisService,
            ResumeJobSearchService resumeJobSearchService) {

        this.resumeService = resumeService;
        this.resumeAnalysisService = resumeAnalysisService;
        this.resumeJobSearchService = resumeJobSearchService;
    }

    public Map<String, Object> uploadAnalyzeAndSearch(
            MultipartFile file) throws IOException {

        // 1. Upload and extract resume
        Resume resume = resumeService.uploadResume(file);

        Long resumeId = resume.getId();

        // 2. Analyze resume using Spring AI
        ResumeAnalysisDTO analysis =
                resumeAnalysisService.analyzeResume(resumeId);

        // 3. Search jobs using Tavily
        List<Job> jobs =
                resumeJobSearchService.searchJobsByResume(resumeId);

        // 4. Return complete workflow result
        return Map.of(
                "message", "Resume processed successfully",
                "resumeId", resumeId,
                "analysis", analysis,
                "totalJobsFound", jobs.size(),
                "jobs", jobs
        );
    }
}
