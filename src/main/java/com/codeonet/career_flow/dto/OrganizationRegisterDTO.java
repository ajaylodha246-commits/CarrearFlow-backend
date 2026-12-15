
package com.codeonet.career_flow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OrganizationRegisterDTO {

    @NotBlank(message = "Organization name is required")
    private String organizationName;

    @NotBlank(message = "Official email is required")
    @Email(message = "Enter a valid email")
    private String officialEmail;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    private String password;

    private String website;

    private String phone;

    private String address;

    private String description;
}
