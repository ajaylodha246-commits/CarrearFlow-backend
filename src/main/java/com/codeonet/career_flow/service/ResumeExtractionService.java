
package com.codeonet.career_flow.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Service
public class ResumeExtractionService {

    public String extractText(MultipartFile file)
            throws IOException {

        String fileName = file.getOriginalFilename();

        if (fileName == null) {
            throw new IllegalArgumentException(
                    "Invalid file name");
        }

        String extension = fileName.substring(
                fileName.lastIndexOf(".") + 1
        ).toLowerCase();

        if (extension.equals("pdf")) {

            try (PDDocument document =
                         Loader.loadPDF(file.getBytes())) {

                PDFTextStripper stripper =
                        new PDFTextStripper();

                return stripper.getText(document);
            }
        }

        else if (extension.equals("docx")) {

            try (XWPFDocument document =
                         new XWPFDocument(
                                 new ByteArrayInputStream(
                                         file.getBytes()))) {

                StringBuilder text = new StringBuilder();

                for (XWPFParagraph paragraph :
                        document.getParagraphs()) {

                    text.append(paragraph.getText())
                            .append("\n");
                }

                return text.toString();
            }
        }

        else {
            throw new IllegalArgumentException(
                    "Only PDF and DOCX files are allowed");
        }
    }
}
