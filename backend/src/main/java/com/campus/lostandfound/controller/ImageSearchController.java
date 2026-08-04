package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.service.impl.SimpleImageSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/image-search")
public class ImageSearchController {

    @Autowired
    private SimpleImageSearchService simpleImageSearchService;

    @PostMapping("/similar")
    public Result<List<Map<String, Object>>> searchSimilarImages(
            @RequestParam("file") MultipartFile file) {
        
        System.out.println("【图片搜索】收到搜索请求，文件名: " + file.getOriginalFilename());
        
        try {
            List<Map<String, Object>> results = simpleImageSearchService.searchSimilarImages(file);
            System.out.println("【图片搜索】搜索完成，返回 " + results.size() + " 个结果");
            return Result.success(results);
        } catch (Exception e) {
            System.out.println("【图片搜索】搜索失败: " + e.getMessage());
            e.printStackTrace();
            return Result.fail("搜索失败: " + e.getMessage());
        }
    }
}
