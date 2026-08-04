package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private static final Logger logger = LoggerFactory.getLogger(UploadController.class);

    private final FileStorageService fileStorageService;

    @Autowired
    public UploadController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping
    public Result<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        logger.info("接收到文件上传请求，文件名：{}", file.getOriginalFilename());

        try {
            // 上传文件到文件存储服务
            String fileUrl = fileStorageService.uploadFile(file, "general", null);
            logger.info("文件上传成功，URL：{}", fileUrl);

            // 构造前端期望的响应格式
            Map<String, String> data = new HashMap<>();
            data.put("url", fileUrl);
            return Result.success(data);
        } catch (IOException e) {
            logger.error("文件上传失败：{}", e.getMessage(), e);
            return Result.error(500, "文件上传失败：" + e.getMessage());
        }
    }
}
