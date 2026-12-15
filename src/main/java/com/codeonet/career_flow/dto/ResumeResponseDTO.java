
package com.codeonet.career_flow.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ResumeResponseDTO {

    private Long id;

    private String fileName;

    private String contentType;

    private LocalDateTime createdAt;

    private Long ownerUserId;

    private Long organizationId;
}
