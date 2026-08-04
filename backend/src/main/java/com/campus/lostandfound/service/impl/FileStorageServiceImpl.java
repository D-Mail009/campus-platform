package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.config.UploadPathProvider;
import com.campus.lostandfound.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageServiceImpl.class);

    private final UploadPathProvider uploadPathProvider;

    public FileStorageServiceImpl(UploadPathProvider uploadPathProvider) {
        this.uploadPathProvider = uploadPathProvider;
    }

    @Override
    public String uploadFile(byte[] fileData, String category, Long relatedId) throws IOException {
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fileName = UUID.randomUUID().toString() + ".jpg";
        String relativePath = category + "/" + relatedId + "/" + datePath + "/" + fileName;

        Path targetPath = uploadPathProvider.getUploadPath().resolve(relativePath);
        Files.createDirectories(targetPath.getParent());
        Files.write(targetPath, fileData);

        logger.info("文件上传成功：{}", relativePath);
        return "/uploads/" + relativePath;
    }

    @Override
    public String uploadFile(MultipartFile file, String category, Long relatedId) throws IOException {
        return uploadFile(file.getBytes(), category, relatedId);
    }

    @Override
    public boolean deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return false;
        }

        try {
            String filePath = fileUrl.replace("/uploads/", "");
            Path targetPath = uploadPathProvider.getUploadPath().resolve(filePath);
            Files.deleteIfExists(targetPath);
            logger.info("文件删除成功：{}", fileUrl);
            return true;
        } catch (IOException e) {
            logger.error("文件删除失败：{}", fileUrl, e);
            return false;
        }
    }
}
