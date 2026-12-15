
package com.codeonet.career_flow.controller;

import com.codeonet.career_flow.entity.Job;
import com.codeonet.career_flow.service.JobService;

import com.codeonet.career_flow.service.ResumeJobSearchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;
    private final ResumeJobSearchService resumeJobSearchService;

    public JobController(
            JobService jobService,
            ResumeJobSearchService resumeJobSearchService) {

        this.jobService = jobService;
        this.resumeJobSearchService = resumeJobSearchService;
    }

    @PostMapping("/search-and-save")
    public List<Job> searchAndSaveJobs(
            @RequestParam("query") String query) {

        return jobService.searchAndSaveJobs(query);
    }

    @GetMapping("/getAll")
    public List<Job> getAllJobs() {
        return jobService.getAllJobs();
    }

    @PostMapping("/search-by-resume/{resumeId}")
    public List<Job> searchByResume(
            @PathVariable Long resumeId) {

        return resumeJobSearchService.searchJobsByResume(resumeId);
    }

    @GetMapping("/recommended/{resumeId}")
    public List<Job> getRecommendedJobs(
            @PathVariable Long resumeId) {

        return resumeJobSearchService.getRecommendedJobs(resumeId);
    }
}
