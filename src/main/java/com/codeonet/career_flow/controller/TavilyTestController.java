
package com.codeonet.career_flow.controller;

import com.codeonet.career_flow.dto.TavilySearchResponseDTO;
import com.codeonet.career_flow.service.TavilySearchService;

import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/tavily")
public class TavilyTestController {

    private final TavilySearchService tavilySearchService;

    public TavilyTestController(
            TavilySearchService tavilySearchService) {

        this.tavilySearchService = tavilySearchService;
    }

    @GetMapping("/test")
    public TavilySearchResponseDTO testSearch(
            @RequestParam(name = "query") String query) {

        System.out.println("Received query: " + query);

        return tavilySearchService.searchJobs(query);
    }
}
