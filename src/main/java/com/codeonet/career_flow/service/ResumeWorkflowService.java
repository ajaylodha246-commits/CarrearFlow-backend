
package com.codeonet.career_flow.service;

import com.codeonet.career_flow.entity.Resume;
import com.codeonet.career_flow.entity.Job;
import com.codeonet.career_flow.entity.AccountType;
import com.codeonet.career_flow.entity.User;

import com.codeonet.career_flow.dto.ResumeAnalysisDTO;
import com.codeonet.career_flow.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResumeWorkflowService {

    private final ResumeService resumeService;
    private final ResumeAnalysisService resumeAnalysisService;
    private final ResumeJobSearchService resumeJobSearchService;
    private final UserRepository userRepository;

    public ResumeWorkflowService(
            ResumeService resumeService,
            ResumeAnalysisService resumeAnalysisService,
            ResumeJobSearchService resumeJobSearchService,
            UserRepository userRepository) {

        this.resumeService = resumeService;
        this.resumeAnalysisService = resumeAnalysisService;
        this.resumeJobSearchService = resumeJobSearchService;
        this.userRepository = userRepository;
    }

    // Upload, analyze and search one resume
    public Map<String, Object> uploadAnalyzeAndSearch(
            MultipartFile file) throws IOException {

        // 1. Upload and extract resume
        Resume resume = resumeService.uploadResume(file);

        Long resumeId = resume.getId();

        // 2. Analyze resume using AI
        ResumeAnalysisDTO analysis =
                resumeAnalysisService.analyzeResume(resumeId);

        // 3. Search matching jobs
        List<Job> jobs =
                resumeJobSearchService.searchJobsByResume(resumeId);

        // 4. Return complete result
        Map<String, Object> result = new HashMap<>();

        result.put("message", "Resume processed successfully");
        result.put("resumeId", resumeId);
        result.put("analysis", analysis);
        result.put("totalJobsFound", jobs.size());
        result.put("jobs", jobs);

        return result;
    }

    // Upload, analyze and search multiple organization resumes
    public Map<String, Object> uploadAnalyzeAndSearchMultiple(
            List<MultipartFile> files) throws IOException {

        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select at least one resume"
            );
        }

        // 1. Identify logged-in user
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new RuntimeException("Please login first");
        }

        // 2. Find user
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User account not found")
                );

        // 3. Only organization accounts can upload multiple resumes
        if (user.getAccountType() != AccountType.ORGANIZATION) {
            throw new RuntimeException(
                    "Only organization accounts can upload multiple resumes"
            );
        }

        // 4. Process every resume
        List<Map<String, Object>> results = new ArrayList<>();

        int totalJobsFound = 0;

        for (MultipartFile file : files) {

            Map<String, Object> result =
                    uploadAnalyzeAndSearch(file);

            results.add(result);

            totalJobsFound +=
                    (Integer) result.get("totalJobsFound");
        }

        // 5. Return complete result
        Map<String, Object> response = new HashMap<>();

        response.put(
                "message",
                "All organization resumes processed successfully"
        );

        response.put("totalResumesUploaded", results.size());
        response.put("totalJobsFound", totalJobsFound);
        response.put("resumeResults", results);

        return response;
    }
}
