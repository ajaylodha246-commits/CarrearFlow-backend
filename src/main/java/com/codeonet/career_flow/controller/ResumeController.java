
package com.codeonet.career_flow.controller;

import com.codeonet.career_flow.service.ResumeWorkflowService;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeWorkflowService workflowService;

    public ResumeController(
            ResumeWorkflowService workflowService) {

        this.workflowService = workflowService;
    }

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
}
