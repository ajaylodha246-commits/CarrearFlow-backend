
package com.codeonet.career_flow.dto;

import com.codeonet.career_flow.entity.AccountType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDTO {

    private String message;

    private Long userId;

    private String name;

    private String email;

    private AccountType accountType;

    private String token;
}
