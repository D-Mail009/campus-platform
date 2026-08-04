package com.campus.lostandfound.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 上传目录提供器。
 * 优先使用配置路径；若不可写则自动回退到用户目录下的固定路径。
 */
@Component
public class UploadPathProvider {

    @Value("${app.file.upload-dir:./uploads}")
    private String uploadDir;

    private volatile Path resolvedPath;

    public Path getUploadPath() {
        if (resolvedPath != null) {
            return resolvedPath;
        }
        synchronized (this) {
            if (resolvedPath == null) {
                resolvedPath = resolveAndPrepareUploadPath();
            }
        }
        return resolvedPath;
    }

    private Path resolveAndPrepareUploadPath() {
        Set<Path> candidates = new LinkedHashSet<>();
        Path configured = Paths.get(uploadDir);
        if (configured.isAbsolute()) {
            candidates.add(configured.normalize());
        } else {
            candidates.add(Paths.get(System.getProperty("user.dir")).resolve(configured).normalize());
            candidates.add(configured.toAbsolutePath().normalize());
        }
        candidates.add(Paths.get(System.getProperty("user.home"), ".campus-lost-found", "uploads").normalize());

        List<String> attempted = new ArrayList<>();
        for (Path candidate : candidates) {
            attempted.add(candidate.toString());
            try {
                Files.createDirectories(candidate);
                if (Files.isDirectory(candidate) && Files.isWritable(candidate)) {
                    return candidate;
                }
            } catch (IOException ignored) {
                // Try the next candidate directory.
            }
        }
        throw new IllegalStateException("无法创建可写上传目录: " + String.join(" | ", attempted));
    }
}

