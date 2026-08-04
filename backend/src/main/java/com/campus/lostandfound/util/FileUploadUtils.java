package com.campus.lostandfound.util;

import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

public class FileUploadUtils {

    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );

    private static final List<String> ALLOWED_DOCUMENT_TYPES = Arrays.asList(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt"
    );

    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024;
    private static final long MAX_DOCUMENT_SIZE = 20 * 1024 * 1024;

    public static boolean isImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return false;
        }
        String extension = getFileExtension(originalFilename).toLowerCase();
        return ALLOWED_IMAGE_TYPES.contains(extension);
    }

    public static boolean isDocumentFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return false;
        }
        String extension = getFileExtension(originalFilename).toLowerCase();
        return ALLOWED_DOCUMENT_TYPES.contains(extension);
    }

    public static boolean isImageSizeValid(MultipartFile file) {
        return file != null && file.getSize() <= MAX_IMAGE_SIZE;
    }

    public static boolean isDocumentSizeValid(MultipartFile file) {
        return file != null && file.getSize() <= MAX_DOCUMENT_SIZE;
    }

    public static String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1);
    }

    public static String sanitizeFilename(String filename) {
        if (filename == null) {
            return "";
        }
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
