
package com.codeonet.career_flow.controller;

import com.codeonet.career_flow.dto.ResumeAnalysisDTO;
import com.codeonet.career_flow.service.OpenRouterService;

import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final OpenRouterService openRouterService;

    public AIController(OpenRouterService openRouterService) {
        this.openRouterService = openRouterService;
    }

    @PostMapping("/analyze-text")
    public ResumeAnalysisDTO analyzeText(
            @RequestBody String resumeText) {

        return openRouterService.analyzeResume(resumeText);
    }
}
