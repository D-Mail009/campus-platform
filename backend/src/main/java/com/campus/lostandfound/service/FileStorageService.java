package com.campus.lostandfound.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileStorageService {
    
    String uploadFile(byte[] fileData, String category, Long relatedId) throws IOException;
    
    String uploadFile(MultipartFile file, String category, Long relatedId) throws IOException;
    
    boolean deleteFile(String fileUrl);
}
