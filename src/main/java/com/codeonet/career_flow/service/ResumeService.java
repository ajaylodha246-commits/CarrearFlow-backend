
package com.codeonet.career_flow.service;

import com.codeonet.career_flow.entity.Resume;
import com.codeonet.career_flow.entity.User;
import com.codeonet.career_flow.entity.Organization;
import com.codeonet.career_flow.entity.AccountType;

import com.codeonet.career_flow.repository.ResumeRepository;
import com.codeonet.career_flow.repository.UserRepository;
import com.codeonet.career_flow.repository.OrganizationRepository;
import java.util.List;
import java.util.ArrayList;
import com.codeonet.career_flow.dto.ResumeResponseDTO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final ResumeExtractionService extractionService;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public ResumeService(
            ResumeRepository resumeRepository,
            ResumeExtractionService extractionService,
            UserRepository userRepository,
            OrganizationRepository organizationRepository) {

        this.resumeRepository = resumeRepository;
        this.extractionService = extractionService;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
    }

    @Transactional
    public Resume uploadResume(MultipartFile file)
            throws IOException {

        // 1. Validate uploaded file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a resume");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null ||
                !(originalName.toLowerCase().endsWith(".pdf") ||
                        originalName.toLowerCase().endsWith(".docx"))) {

            throw new IllegalArgumentException(
                    "Only PDF and DOCX files are allowed");
        }

        // 2. Extract text from resume
        String extractedText =
                extractionService.extractText(file);

        if (extractedText == null ||
                extractedText.isBlank()) {

            throw new IllegalArgumentException(
                    "No readable text found in resume");
        }

        // 3. Create upload directory
        Path directory = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(directory);

        // 4. Generate unique filename
        String extension = originalName.substring(
                originalName.lastIndexOf("."));

        String uniqueName =
                UUID.randomUUID() + extension.toLowerCase();

        Path targetPath = directory.resolve(uniqueName);

        // 5. Store uploaded file
        Files.copy(
                file.getInputStream(),
                targetPath,
                StandardCopyOption.REPLACE_EXISTING
        );

        // 6. Identify logged-in user from JWT
        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new RuntimeException("Please login first");
        }

        String email = authentication.getName();

        // 7. Find user in database
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User account not found")
                );

        // 8. Create Resume entity
        Resume resume = new Resume();

        resume.setFileName(originalName);
        resume.setFilePath(targetPath.toString());
        resume.setContentType(file.getContentType());
        resume.setExtractedText(extractedText);

        // 9. Set resume ownership
        if (user.getAccountType() == AccountType.INDIVIDUAL) {

            resume.setOwnerUser(user);
            resume.setOrganization(null);

        } else if (user.getAccountType() == AccountType.ORGANIZATION) {

            Organization organization =
                    organizationRepository.findByUser_Id(user.getId())
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Organization profile not found"
                                    )
                            );

            resume.setOrganization(organization);
            resume.setOwnerUser(null);

        } else {
            throw new RuntimeException("Invalid account type");
        }

        // 10. Save resume in MySQL
        return resumeRepository.save(resume);
    }


    @Transactional
    public List<Resume> uploadMultipleResumes(List<MultipartFile> files)
            throws IOException {

        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select at least one resume"
            );
        }

        // Identify logged-in user
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new RuntimeException("Please login first");
        }

        // Find user
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User account not found")
                );

        // Only organizations can upload multiple resumes
        if (user.getAccountType() != AccountType.ORGANIZATION) {
            throw new RuntimeException(
                    "Only organization accounts can upload multiple resumes"
            );
        }

        // Upload all resumes
        List<Resume> uploadedResumes = new ArrayList<>();

        for (MultipartFile file : files) {
            Resume resume = uploadResume(file);
            uploadedResumes.add(resume);
        }

        return uploadedResumes;
    }


    @Transactional(readOnly = true)
    public List<ResumeResponseDTO> getMyResumes() {

        // Get logged-in user
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new RuntimeException("Please login first");
        }

        // Find user from database
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User account not found")
                );

        List<Resume> resumes;

        // Individual account
        if (user.getAccountType() == AccountType.INDIVIDUAL) {

            resumes = resumeRepository.findByOwnerUser_Id(user.getId());

        }
        // Organization account
        else if (user.getAccountType() == AccountType.ORGANIZATION) {

            Organization organization =
                    organizationRepository.findByUser_Id(user.getId())
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Organization profile not found"
                                    )
                            );

            resumes = resumeRepository.findByOrganization_Id(
                    organization.getId()
            );

        } else {
            throw new RuntimeException("Invalid account type");
        }

        // Convert entities into response DTOs
        return resumes.stream().map(resume -> {

            ResumeResponseDTO dto = new ResumeResponseDTO();

            dto.setId(resume.getId());
            dto.setFileName(resume.getFileName());
            dto.setContentType(resume.getContentType());
            dto.setCreatedAt(resume.getCreatedAt());

            if (resume.getOwnerUser() != null) {
                dto.setOwnerUserId(resume.getOwnerUser().getId());
            }

            if (resume.getOrganization() != null) {
                dto.setOrganizationId(
                        resume.getOrganization().getId()
                );
            }

            return dto;

        }).collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public Resume getMyResume(Long resumeId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new RuntimeException("Please login first");
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User account not found")
                );

        if (user.getAccountType() == AccountType.INDIVIDUAL) {

            return resumeRepository
                    .findByIdAndOwnerUser_Id(resumeId, user.getId())
                    .orElseThrow(() ->
                            new RuntimeException("Resume not found or access denied")
                    );
        }

        if (user.getAccountType() == AccountType.ORGANIZATION) {

            Organization organization =
                    organizationRepository.findByUser_Id(user.getId())
                            .orElseThrow(() ->
                                    new RuntimeException("Organization not found")
                            );

            return resumeRepository
                    .findByIdAndOrganization_Id(
                            resumeId,
                            organization.getId()
                    )
                    .orElseThrow(() ->
                            new RuntimeException("Resume not found or access denied")
                    );
        }

        throw new RuntimeException("Invalid account type");
    }



}
