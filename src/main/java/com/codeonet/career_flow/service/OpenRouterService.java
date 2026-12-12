
package com.codeonet.career_flow.service;

import com.codeonet.career_flow.dto.ResumeAnalysisDTO;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class OpenRouterService {

    private final ChatClient chatClient;

    public OpenRouterService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public ResumeAnalysisDTO analyzeResume(String resumeText) {

        return chatClient.prompt()

                .system("""
                    You are an expert resume analyzer.

                    Analyze the candidate's resume carefully.

                    Extract:
                    1. Candidate name
                    2. Technical and professional skills
                    3. Total experience in years
                    4. Experience summary
                    5. Education
                    6. Suitable preferred job roles
                    7. Location
                    8. Professional summary

                    Rules:
                    - Only use information supported by the resume.
                    - Do not invent experience or qualifications.
                    - If information is unavailable, return null
                      or an empty list.
                    - Calculate experience from actual dates
                      where possible.
                    - Return structured information.
                    """)

                .user("Analyze this resume:\n\n" + resumeText)

                .call()

                .entity(ResumeAnalysisDTO.class);
    }
}
