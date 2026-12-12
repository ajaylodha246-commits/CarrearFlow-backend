
package com.codeonet.career_flow.service;

import com.codeonet.career_flow.dto.TavilySearchResponseDTO;
import com.codeonet.career_flow.entity.Job;
import com.codeonet.career_flow.repository.JobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.*;

@Service
public class JobService {

    private final TavilySearchService tavilySearchService;
    private final JobRepository jobRepository;

    public JobService(
            TavilySearchService tavilySearchService,
            JobRepository jobRepository) {

        this.tavilySearchService = tavilySearchService;
        this.jobRepository = jobRepository;
    }

    @Transactional
    public List<Job> searchAndSaveJobs(String query) {

        TavilySearchResponseDTO response =
                tavilySearchService.searchJobs(query);

        List<Job> matchedJobs = new ArrayList<>();

        if (response == null || response.results() == null) {
            return matchedJobs;
        }

        // Avoid duplicate results within the same search
        Map<String, Job> uniqueJobs = new LinkedHashMap<>();

        for (TavilySearchResponseDTO.Result result :
                response.results()) {

            if (result.url() == null || result.url().isBlank()) {
                continue;
            }

            String url = result.url().trim();

            // Check whether job already exists in MySQL
            Job job = jobRepository.findByJobUrl(url)
                    .orElseGet(() -> {

                        Job newJob = new Job();

                        newJob.setJobTitle(result.title());
                        newJob.setJobUrl(url);
                        newJob.setJobDescription(result.content());
                        newJob.setSearchQuery(query);
                        newJob.setRelevanceScore(result.score());
                        newJob.setSource(extractSource(url));

                        // Save only new jobs
                        return jobRepository.save(newJob);
                    });

            uniqueJobs.putIfAbsent(url, job);
        }

        matchedJobs.addAll(uniqueJobs.values());

        return matchedJobs;
    }

    private String extractSource(String url) {

        try {
            String host = URI.create(url).getHost();

            return host != null ? host : "Unknown";

        } catch (Exception e) {
            return "Unknown";
        }
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }
}
