
package com.codeonet.career_flow.dto;

import java.util.List;

public record TavilySearchResponseDTO(
        List<Result> results
) {

    public record Result(
            String title,
            String url,
            String content,
            Double score
    ) {
    }
}
