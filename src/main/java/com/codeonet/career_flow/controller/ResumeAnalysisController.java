
package com.codeonet.career_flow.controller;

import com.codeonet.career_flow.dto.ResumeAnalysisDTO;
import com.codeonet.career_flow.service.ResumeAnalysisService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/ai")
public class ResumeAnalysisController {

    private final ResumeAnalysisService analysisService;

    public ResumeAnalysisController(
            ResumeAnalysisService analysisService) {

        this.analysisService = analysisService;
    }

    @PostMapping("/analyze/{resumeId}")
    public ResponseEntity<ResumeAnalysisDTO> analyzeResume(
            @PathVariable Long resumeId) {

        ResumeAnalysisDTO result =
                analysisService.analyzeResume(resumeId);

        return ResponseEntity.ok(result);
    }
}
