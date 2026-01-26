package com.smart.warehouse.services;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String saveFile(MultipartFile file);
    void deleteFile(String relativePath);
    Resource loadFileAsResource(String relativePath);
}
