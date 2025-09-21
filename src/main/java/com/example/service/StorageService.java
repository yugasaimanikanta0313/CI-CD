package com.example.service;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    String saveFile(MultipartFile file, String subdirectory) throws IOException;
    byte[] loadFile(String relativePath) throws IOException;
}

