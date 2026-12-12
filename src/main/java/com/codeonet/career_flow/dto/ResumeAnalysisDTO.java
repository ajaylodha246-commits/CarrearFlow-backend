
package com.codeonet.career_flow.dto;

import lombok.Data;
import java.util.List;

@Data
public class ResumeAnalysisDTO {

    private String candidateName;

    private List<String> skills;

    private Double experienceYears;

    private String experienceSummary;

    private String education;

    private List<String> preferredRoles;

    private String location;

    private String professionalSummary;
}
