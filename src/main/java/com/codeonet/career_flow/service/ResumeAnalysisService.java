
package com.codeonet.career_flow.service;

import com.codeonet.career_flow.dto.ResumeAnalysisDTO;
import com.codeonet.career_flow.entity.Resume;
import com.codeonet.career_flow.entity.ResumeAnalysis;
import com.codeonet.career_flow.repository.ResumeAnalysisRepository;
import com.codeonet.career_flow.repository.ResumeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumeAnalysisService {

    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final OpenRouterService openRouterService;

    public ResumeAnalysisService(
            ResumeRepository resumeRepository,
            ResumeAnalysisRepository analysisRepository,
            OpenRouterService openRouterService) {

        this.resumeRepository = resumeRepository;
        this.analysisRepository = analysisRepository;
        this.openRouterService = openRouterService;
    }

    @Transactional
    public ResumeAnalysisDTO analyzeResume(Long resumeId) {

        // 1. Find uploaded resume
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                        new RuntimeException("Resume not found"));

        // 2. Get extracted resume text
        String resumeText = resume.getExtractedText();

        if (resumeText == null || resumeText.isBlank()) {
            throw new RuntimeException(
                    "Resume text is empty");
        }

        // 3. Send resume to AI
        ResumeAnalysisDTO dto =
                openRouterService.analyzeResume(resumeText);

        // 4. Find existing analysis or create new one
        ResumeAnalysis analysis =
                analysisRepository.findByResume_Id(resumeId)
                        .orElseGet(ResumeAnalysis::new);

        // 5. Connect analysis with resume
        analysis.setResume(resume);

        // 6. Copy AI results into entity
        analysis.setCandidateName(dto.getCandidateName());
        analysis.setSkills(dto.getSkills());
        analysis.setExperienceYears(dto.getExperienceYears());
        analysis.setExperienceSummary(dto.getExperienceSummary());
        analysis.setEducation(dto.getEducation());
        analysis.setPreferredRoles(dto.getPreferredRoles());
        analysis.setLocation(dto.getLocation());
        analysis.setProfessionalSummary(
                dto.getProfessionalSummary());

        // 7. Save analysis in MySQL
        analysisRepository.save(analysis);

        // 8. Return AI analysis
        return dto;
    }


    @Transactional(readOnly = true)
    public ResumeAnalysisDTO getSavedAnalysis(Long resumeId) {

        // Find saved analysis in database
        ResumeAnalysis analysis =
                analysisRepository.findByResume_Id(resumeId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Analysis not found for this resume"
                                )
                        );

        // Convert entity into DTO
        ResumeAnalysisDTO dto = new ResumeAnalysisDTO();

        dto.setCandidateName(analysis.getCandidateName());
        dto.setSkills(analysis.getSkills());
        dto.setExperienceYears(analysis.getExperienceYears());
        dto.setExperienceSummary(analysis.getExperienceSummary());
        dto.setEducation(analysis.getEducation());
        dto.setPreferredRoles(analysis.getPreferredRoles());
        dto.setLocation(analysis.getLocation());
        dto.setProfessionalSummary(
                analysis.getProfessionalSummary()
        );

        return dto;
    }

}
