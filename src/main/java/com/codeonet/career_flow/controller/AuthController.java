
package com.codeonet.career_flow.controller;

import com.codeonet.career_flow.dto.AuthResponseDTO;
import com.codeonet.career_flow.dto.IndividualRegisterDTO;
import com.codeonet.career_flow.dto.LoginRequestDTO;
import com.codeonet.career_flow.dto.OrganizationRegisterDTO;
import com.codeonet.career_flow.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request) {

        AuthResponseDTO response = authService.login(request);

        return ResponseEntity.ok(response);
    }


    // Individual Registration
    @PostMapping("/register/individual")
    public ResponseEntity<AuthResponseDTO> registerIndividual(
            @Valid @RequestBody IndividualRegisterDTO request) {

        AuthResponseDTO response =
                authService.registerIndividual(request);

        return ResponseEntity.ok(response);
    }

    // Organization Registration
    @PostMapping("/register/organization")
    public ResponseEntity<AuthResponseDTO> registerOrganization(
            @Valid @RequestBody OrganizationRegisterDTO request) {

        AuthResponseDTO response =
                authService.registerOrganization(request);

        return ResponseEntity.ok(response);
    }
}
