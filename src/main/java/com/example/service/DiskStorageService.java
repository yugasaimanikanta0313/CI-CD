package com.example.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@ConditionalOnProperty(name = "upload.directory", havingValue = "file", matchIfMissing = true)
public class DiskStorageService implements StorageService {

    @Value("${upload.directory}")
    private String uploadDir;

    @Override
    public String saveFile(MultipartFile file, String subdirectory) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String filename = UUID.randomUUID() + "-" + file.getOriginalFilename();
        Path dir = Paths.get(uploadDir, subdirectory);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }

        Path filePath = dir.resolve(filename);
        Files.write(filePath, file.getBytes());

        return subdirectory + "/" + filename;
    }

    @Override
    public byte[] loadFile(String relativePath) throws IOException {
        Path filePath = Paths.get(uploadDir, relativePath);
        return Files.readAllBytes(filePath);
    }
}
