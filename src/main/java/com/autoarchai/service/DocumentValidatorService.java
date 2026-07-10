package com.autoarchai.service;

import com.autoarchai.exception.InvalidFileException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Service
public class DocumentValidatorService {

    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "docx", "txt");

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain"
    );

    private static final List<String> BLOCKED_EXTENSIONS = Arrays.asList("exe", "zip", "rar", "7z", "tar", "gz", "gif", "png", "jpg", "jpeg", "bmp", "svg", "ico", "dll", "bat", "sh", "msi");

    public void validate(MultipartFile file) {
        validateFileNotEmpty(file);
        validateFileSize(file);
        String extension = validateExtension(file);
        validateMimeType(file, extension);
    }

    private void validateFileNotEmpty(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("Uploaded file is empty");
        }
    }

    private void validateFileSize(MultipartFile file) {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidFileException(
                    "File size exceeds maximum allowed size of 50MB. File was: " + file.getSize() + " bytes");
        }
        if (file.getSize() == 0) {
            throw new InvalidFileException("Uploaded file has zero bytes");
        }
    }

    private String validateExtension(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (StringUtils.isBlank(filename)) {
            throw new InvalidFileException("File has no name");
        }

        validateFilenameSafe(filename);

        String extension = getExtension(filename);

        if (BLOCKED_EXTENSIONS.contains(extension)) {
            throw new InvalidFileException("File type ." + extension + " is not allowed");
        }

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new InvalidFileException(
                    "Unsupported file type: ." + extension + ". Allowed types: PDF, DOCX, TXT");
        }

        return extension;
    }

    private void validateFilenameSafe(String filename) {
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new InvalidFileException("Filename contains invalid path characters");
        }
    }

    private void validateMimeType(MultipartFile file, String extension) {
        String mimeType = file.getContentType();
        if (mimeType == null) {
            if ("txt".equals(extension)) {
                return;
            }
            throw new InvalidFileException("Could not determine file type");
        }

        if ("txt".equals(extension) && !mimeType.startsWith("text/")) {
            throw new InvalidFileException("Invalid MIME type for TXT file: " + mimeType);
        }

        if (!ALLOWED_MIME_TYPES.contains(mimeType) && !mimeType.startsWith("text/")) {
            throw new InvalidFileException("Invalid MIME type: " + mimeType);
        }
    }

    public String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1 || lastDot == filename.length() - 1) {
            throw new InvalidFileException("File has no extension: " + filename);
        }
        return filename.substring(lastDot + 1).toLowerCase();
    }

}
