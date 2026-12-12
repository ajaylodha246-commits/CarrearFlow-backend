
package com.codeonet.career_flow.service;

import com.codeonet.career_flow.dto.TavilySearchResponseDTO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class TavilySearchService {

    private final RestClient restClient;

    @Value("${tavily.api.key}")
    private String apiKey;

    public TavilySearchService(
            @Value("${tavily.api.url}") String apiUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .build();
    }

    public TavilySearchResponseDTO searchJobs(String query) {

        Map<String, Object> request = Map.of(
                "api_key", apiKey,
                "query", query,
                "search_depth", "basic",
                "topic", "general",
                "max_results", 10
        );

        return restClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(TavilySearchResponseDTO.class);
    }
}
