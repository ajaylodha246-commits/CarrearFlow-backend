
package com.codeonet.career_flow.service;

import com.codeonet.career_flow.dto.AuthResponseDTO;
import com.codeonet.career_flow.dto.IndividualRegisterDTO;
import com.codeonet.career_flow.dto.OrganizationRegisterDTO;
import com.codeonet.career_flow.entity.AccountType;
import com.codeonet.career_flow.entity.Organization;
import com.codeonet.career_flow.security.JwtService;
import com.codeonet.career_flow.dto.LoginRequestDTO;
import com.codeonet.career_flow.entity.User;
import com.codeonet.career_flow.repository.OrganizationRepository;
import com.codeonet.career_flow.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Individual Registration
    @Transactional
    public AuthResponseDTO registerIndividual(
            IndividualRegisterDTO request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        user.setAccountType(AccountType.INDIVIDUAL);

        User savedUser = userRepository.save(user);

        return new AuthResponseDTO(
                "Individual registered successfully",
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getAccountType(),
                null
        );
    }

    // Organization Registration
    @Transactional
    public AuthResponseDTO registerOrganization(
            OrganizationRegisterDTO request) {

        if (userRepository.existsByEmail(request.getOfficialEmail())) {
            throw new RuntimeException("Email already registered");
        }

        if (organizationRepository.existsByOfficialEmail(
                request.getOfficialEmail())) {
            throw new RuntimeException(
                    "Organization email already registered"
            );
        }

        User user = new User();

        user.setName(request.getOrganizationName());
        user.setEmail(request.getOfficialEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        user.setAccountType(AccountType.ORGANIZATION);

        User savedUser = userRepository.save(user);

        Organization organization = new Organization();

        organization.setUser(savedUser);
        organization.setOrganizationName(
                request.getOrganizationName()
        );
        organization.setOfficialEmail(
                request.getOfficialEmail()
        );
        organization.setWebsite(request.getWebsite());
        organization.setPhone(request.getPhone());
        organization.setAddress(request.getAddress());
        organization.setDescription(request.getDescription());

        organizationRepository.save(organization);

        return new AuthResponseDTO(
                "Organization registered successfully",
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getAccountType(),
                null
        );
    }


    public AuthResponseDTO login(LoginRequestDTO request) {

        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password")
                );

        // Check account status
        if (!user.isEnabled()) {
            throw new RuntimeException("Account is disabled");
        }

        // Verify password
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new RuntimeException("Invalid email or password");
        }

        // Generate JWT token
        String token = jwtService.generateToken(user);

        // Return login response
        return new AuthResponseDTO(
                "Login successful",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAccountType(),
                token
        );
    }

}
