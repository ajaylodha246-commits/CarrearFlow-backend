
package com.codeonet.career_flow.controller;

import com.codeonet.career_flow.dto.ResumeAnalysisDTO;
import com.codeonet.career_flow.service.ResumeAnalysisService;
import com.codeonet.career_flow.service.ResumeWorkflowService;
import com.codeonet.career_flow.entity.Job;
import com.codeonet.career_flow.service.ResumeJobSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.codeonet.career_flow.dto.ResumeResponseDTO;
import com.codeonet.career_flow.service.ResumeService;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeWorkflowService workflowService;
    private final ResumeJobSearchService resumeJobSearchService;

    private final ResumeAnalysisService resumeAnalysisService;
    private final ResumeService resumeService;

    public ResumeController(
            ResumeWorkflowService workflowService,
            ResumeService resumeService,
            ResumeAnalysisService resumeAnalysisService,
            ResumeJobSearchService resumeJobSearchService) {

        this.workflowService = workflowService;
        this.resumeService = resumeService;
        this.resumeAnalysisService = resumeAnalysisService;
        this.resumeJobSearchService = resumeJobSearchService;
    }


    @GetMapping("/{resumeId}/jobs")
    public ResponseEntity<?> getRecommendedJobs(
            @PathVariable Long resumeId) {

        try {

            // 1. Verify resume ownership
            resumeService.getMyResume(resumeId);

            // 2. Retrieve saved job recommendations
            List<Job> jobs =
                    resumeJobSearchService.getRecommendedJobs(resumeId);

            // 3. Return results
            return ResponseEntity.ok(
                    Map.of(
                            "resumeId", resumeId,
                            "totalJobs", jobs.size(),
                            "jobs", jobs
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }



    @GetMapping("/{resumeId}/analysis")
    public ResponseEntity<?> getResumeAnalysis(
            @PathVariable Long resumeId) {

        try {

            // Verify that the logged-in user owns this resume
            resumeService.getMyResume(resumeId);

            // Retrieve saved analysis without calling AI again
            ResumeAnalysisDTO analysis =
                    resumeAnalysisService.getSavedAnalysis(resumeId);

            return ResponseEntity.ok(analysis);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }


    // Upload one resume
    @PostMapping(
            value = "/upload",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file) {

        try {

            Map<String, Object> result =
                    workflowService.uploadAnalyzeAndSearch(file);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(result);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (IOException e) {

            return ResponseEntity
                    .internalServerError()
                    .body("Resume upload failed");

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body("Resume processing failed: " + e.getMessage());
        }
    }

    // Upload multiple resumes for organization
    @PostMapping(
            value = "/upload-multiple",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<?> uploadMultipleResumes(
            @RequestParam("files") List<MultipartFile> files) {

        try {

            Map<String, Object> result =
                    workflowService.uploadAnalyzeAndSearchMultiple(files);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(result);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (IOException e) {

            return ResponseEntity
                    .internalServerError()
                    .body("Multiple resume upload failed");

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body("Resume processing failed: " + e.getMessage());
        }
    }

    @GetMapping("/my-resumes")
    public ResponseEntity<?> getMyResumes() {

        try {

            List<ResumeResponseDTO> resumes =
                    resumeService.getMyResumes();

            return ResponseEntity.ok(resumes);

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body(e.getMessage());
        }
    }

}
