package com.autoarchai.storage;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class LocalFileStorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalFileStorageService.class);

    private final Path uploadDir;

    public LocalFileStorageService(@Value("${app.storage.local.upload-dir:uploads}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(uploadDir);
            log.info("Local file storage initialized at: {}", uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory: " + uploadDir, e);
        }
    }

    @Override
    public String store(InputStream inputStream, String storedFilename, long contentLength) {
        try {
            Path targetPath = uploadDir.resolve(storedFilename).normalize();
            if (!targetPath.startsWith(uploadDir)) {
                throw new SecurityException("Cannot store file outside upload directory");
            }
            Files.createDirectories(targetPath.getParent());
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.debug("Stored file: {}", targetPath);
            return targetPath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + storedFilename, e);
        }
    }

    @Override
    public Resource loadAsResource(String storagePath) {
        try {
            Path file = Paths.get(storagePath).normalize();
            if (!file.startsWith(uploadDir)) {
                throw new SecurityException("Cannot access file outside upload directory");
            }
            Resource resource = new FileSystemResource(file);
            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("File not found or not readable: " + storagePath);
            }
            return resource;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load file: " + storagePath, e);
        }
    }

    @Override
    public Path loadPath(String storagePath) {
        Path file = Paths.get(storagePath).normalize();
        if (!file.startsWith(uploadDir)) {
            throw new SecurityException("Cannot access file outside upload directory");
        }
        return file;
    }

    @Override
    public void delete(String storagePath) {
        try {
            Path file = Paths.get(storagePath).normalize();
            if (!file.startsWith(uploadDir)) {
                throw new SecurityException("Cannot delete file outside upload directory");
            }
            Files.deleteIfExists(file);
            log.debug("Deleted file: {}", file);
        } catch (IOException e) {
            log.warn("Failed to delete file: {}", storagePath, e);
        }
    }

    @Override
    public boolean exists(String storagePath) {
        return Files.exists(Paths.get(storagePath));
    }

    @Override
    public String getStorageLocation() {
        return uploadDir.toString();
    }

}
