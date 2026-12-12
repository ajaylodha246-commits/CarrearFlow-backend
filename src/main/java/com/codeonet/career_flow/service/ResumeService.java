
package com.codeonet.career_flow.service;

import com.codeonet.career_flow.entity.Resume;
import com.codeonet.career_flow.repository.ResumeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

    @Value("${app.upload.dir}")
    private String uploadDir;

    public ResumeService(
            ResumeRepository resumeRepository,
            ResumeExtractionService extractionService) {

        this.resumeRepository = resumeRepository;
        this.extractionService = extractionService;
    }

    public Resume uploadResume(MultipartFile file)
            throws IOException {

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

        // Extract text from resume
        String extractedText =
                extractionService.extractText(file);

        if (extractedText == null ||
                extractedText.isBlank()) {
            throw new IllegalArgumentException(
                    "No readable text found in resume");
        }

        // Create upload directory
        Path directory = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(directory);

        // Generate unique filename
        String extension = originalName.substring(
                originalName.lastIndexOf("."));

        String uniqueName =
                UUID.randomUUID() + extension.toLowerCase();

        Path targetPath = directory.resolve(uniqueName);

        // Store uploaded file
        Files.copy(
                file.getInputStream(),
                targetPath,
                StandardCopyOption.REPLACE_EXISTING
        );

        // Create Resume entity
        Resume resume = new Resume();

        resume.setFileName(originalName);
        resume.setFilePath(targetPath.toString());
        resume.setContentType(file.getContentType());
        resume.setExtractedText(extractedText);

        // Save in MySQL
        return resumeRepository.save(resume);
    }
}
