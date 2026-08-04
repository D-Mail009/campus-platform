package com.campus.lostandfound.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传服务接口。
 */
public interface UploadService {

    /**
     * 上传文件并返回访问 URL。
     * 
     * @param file 上传的文件
     * @return 文件访问 URL
     */
    String uploadFile(MultipartFile file);
}