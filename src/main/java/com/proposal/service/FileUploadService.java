package com.proposal.service;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Service
public class FileUploadService {
    private static final Logger logger = LoggerFactory.getLogger(FileUploadService.class);

    @Value("${generation.max-file-size:20971520}")
    private long maxFileSize;

    @Value("${generation.supported-file-types:txt,md,docx}")
    private String supportedTypesConfig;

    @Value("${file.upload.temp-dir:./uploads/temp}")
    private String tempDir;

    public String parseFile(MultipartFile file) throws IOException {
        // Validate file
        validateFile(file);

        String filename = file.getOriginalFilename();
        String extension = getFileExtension(filename).toLowerCase();

        switch (extension) {
            case "txt":
                return parseTextFile(file);
            case "md":
                return parseMarkdownFile(file);
            case "docx":
                return parseDocxFile(file);
            default:
                throw new IllegalArgumentException("Unsupported file type: " + extension);
        }
    }

    private String parseTextFile(MultipartFile file) throws IOException {
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        return sanitizeContent(content);
    }

    private String parseMarkdownFile(MultipartFile file) throws IOException {
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        // Preserve markdown structure but sanitize
        return sanitizeContent(content);
    }

    private String parseDocxFile(MultipartFile file) throws IOException {
        try (XWPFDocument document = new XWPFDocument(file.getInputStream())) {
            StringBuilder content = new StringBuilder();

            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String text = paragraph.getText();
                if (text != null && !text.trim().isEmpty()) {
                    content.append(text).append("\n");
                }
            }

            return sanitizeContent(content.toString());
        } catch (Exception e) {
            logger.error("Error parsing DOCX file", e);
            throw new IOException("Failed to parse DOCX file: " + e.getMessage(), e);
        }
    }

    private void validateFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        // Check file size
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of " + maxFileSize + " bytes");
        }

        // Check file type
        String filename = file.getOriginalFilename();
        if (filename == null || filename.isEmpty()) {
            throw new IllegalArgumentException("Invalid filename");
        }

        String extension = getFileExtension(filename).toLowerCase();
        Set<String> supportedTypes = new HashSet<>(Arrays.asList(supportedTypesConfig.split(",")));

        if (!supportedTypes.contains(extension)) {
            throw new IllegalArgumentException("Unsupported file type: " + extension + ". Supported types: " + supportedTypesConfig);
        }
    }

    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0 && lastDot < filename.length() - 1) {
            return filename.substring(lastDot + 1);
        }
        return "";
    }

    private String sanitizeContent(String content) {
        if (content == null) {
            return "";
        }

        // Remove null bytes
        content = content.replace("\0", "");

        // Normalize whitespace (preserve structure but remove excessive spaces)
        content = content.replaceAll("  +", " "); // Multiple spaces → single space
        content = content.replaceAll("\n\n\n+", "\n\n"); // Multiple newlines → double newline

        // Trim leading/trailing whitespace
        content = content.trim();

        return content;
    }

    public String truncateText(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }

        String truncated = text.substring(0, maxLength);

        // Try to truncate at a sentence boundary
        int lastPeriod = truncated.lastIndexOf('.');
        int lastNewline = truncated.lastIndexOf('\n');
        int cutPoint = Math.max(lastPeriod, lastNewline);

        if (cutPoint > maxLength * 0.8) {
            truncated = truncated.substring(0, cutPoint + 1);
        }

        return truncated + "\n...[текст сокращен]";
    }

    public boolean isTextFile(String filename) {
        return filename.endsWith(".txt") || filename.endsWith(".md");
    }

    public boolean isDocxFile(String filename) {
        return filename.endsWith(".docx");
    }
}
