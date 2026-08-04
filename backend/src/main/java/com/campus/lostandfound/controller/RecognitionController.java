package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.MatchResponse;
import com.campus.lostandfound.dto.RecognitionAnalyzeRequest;
import com.campus.lostandfound.dto.RecognitionAnalyzeResponse;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.service.RecognitionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recognition")
public class RecognitionController {

    private static final Logger logger = LoggerFactory.getLogger(RecognitionController.class);

    @Autowired
    private RecognitionService recognitionService;

    @PostMapping("/analyze")
    public Result<RecognitionAnalyzeResponse> analyzeImage(@RequestBody RecognitionAnalyzeRequest request) {
        logger.info("收到图像识别请求，类型：{}", request.getTypes());

        try {
            String[] types = request.getTypes() != null
                    ? request.getTypes().toArray(new String[0])
                    : new String[] { "OBJECT", "OCR" };

            RecognitionAnalyzeResponse response = recognitionService.analyzeImage(
                    request.getImageBase64(),
                    types);

            return Result.success(response);
        } catch (Exception e) {
            logger.error("图像识别失败：{}", e.getMessage(), e);
            return Result.fail("图像识别失败：" + e.getMessage());
        }
    }

    @GetMapping("/match")
    public Result<MatchResponse> findMatches(
            @RequestParam Long postId,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        logger.info("收到智能匹配请求，postId：{}，limit：{}", postId, limit);

        try {
            MatchResponse response = recognitionService.findMatches(postId, limit);
            return Result.success(response);
        } catch (Exception e) {
            logger.error("智能匹配失败：{}", e.getMessage(), e);
            return Result.fail("智能匹配失败：" + e.getMessage());
        }
    }
}
