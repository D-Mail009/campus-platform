package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.lostandfound.dto.MatchResponse;
import com.campus.lostandfound.dto.RecognitionAnalyzeResponse;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.config.UploadPathProvider;
import com.campus.lostandfound.service.BaiduAIService;
import com.campus.lostandfound.service.NotificationService;
import com.campus.lostandfound.service.RecognitionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Base64;
import java.util.ArrayList;

@Service
public class RecognitionServiceImpl implements RecognitionService {

    private static final Logger logger = LoggerFactory.getLogger(RecognitionServiceImpl.class);

    @Autowired
    private BaiduAIService baiduAIService;

    @Autowired
    private ItemPostMapper itemPostMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UploadPathProvider uploadPathProvider;

    @Override
    public RecognitionAnalyzeResponse analyzeImage(String imageBase64, String[] types) {
        logger.info("开始图像识别分析，类型：{}", Arrays.toString(types));

        RecognitionAnalyzeResponse response = new RecognitionAnalyzeResponse();

        try {
            logger.info("接收到的imageBase64长度：{}", imageBase64 != null ? imageBase64.length() : 0);

            if (imageBase64 == null || imageBase64.isEmpty()) {
                logger.warn("图像base64为空");
                response.setObjectResult(new RecognitionAnalyzeResponse.ObjectResult());
                response.getObjectResult().setItems(new ArrayList<>());
                response.setOcrResult(new RecognitionAnalyzeResponse.OcrResult());
                response.getOcrResult().setWords(new ArrayList<>());
                response.setSuggestions(new RecognitionAnalyzeResponse.Suggestions());
                response.getSuggestions().setCategory("其他");
                response.getSuggestions().setDescription("未识别到内容");
                return response;
            }

            byte[] imageBytes = Base64.getDecoder().decode(imageBase64);
            logger.info("解码后的图像字节长度：{}", imageBytes.length);

            StringBuilder recognitionText = new StringBuilder();

            for (String type : types) {
                if ("OBJECT".equals(type)) {
                    logger.info("开始物体识别");
                    String objectResult = baiduAIService.recognizeImage(imageBytes);
                    logger.info("物体识别结果：{}", objectResult);
                    response.setObjectResult(buildObjectResult(objectResult));
                    if (response.getObjectResult().getItems() == null) {
                        response.getObjectResult().setItems(new ArrayList<>());
                    }
                    recognitionText.append(objectResult);
                } else if ("OCR".equals(type)) {
                    logger.info("开始文字识别");
                    String ocrResult = baiduAIService.recognizeText(imageBytes);
                    logger.info("文字识别结果：{}", ocrResult);
                    response.setOcrResult(buildOcrResult(ocrResult));
                    if (response.getOcrResult().getWords() == null) {
                        response.getOcrResult().setWords(new ArrayList<>());
                    }
                    recognitionText.append(" ").append(ocrResult);
                }
            }

            response.setSuggestions(buildSuggestions(response, recognitionText.toString()));
            if (response.getSuggestions() == null) {
                response.setSuggestions(new RecognitionAnalyzeResponse.Suggestions());
                response.getSuggestions().setCategory("其他");
                response.getSuggestions().setDescription("未识别到内容");
            } else {
                if (response.getSuggestions().getCategory() == null) {
                    response.getSuggestions().setCategory("其他");
                }
                if (response.getSuggestions().getDescription() == null) {
                    response.getSuggestions().setDescription("未识别到内容");
                }
            }

            response.setImageFeature(buildImageFeature(imageBytes));

            logger.info("图像识别分析完成，结果：{}", recognitionText);
            return response;

        } catch (Exception e) {
            logger.error("图像识别分析失败：{}", e.getMessage(), e);
            // 发生异常时，初始化所有字段，避免返回null
            response.setObjectResult(new RecognitionAnalyzeResponse.ObjectResult());
            response.getObjectResult().setItems(new ArrayList<>());
            response.setOcrResult(new RecognitionAnalyzeResponse.OcrResult());
            response.getOcrResult().setWords(new ArrayList<>());
            response.setSuggestions(new RecognitionAnalyzeResponse.Suggestions());
            response.getSuggestions().setCategory("其他");
            response.getSuggestions().setDescription("识别失败：" + e.getMessage());
            return response;
        }
    }

    @Override
    public MatchResponse findMatches(Long postId, Integer limit) {
        logger.info("开始查找匹配项，postId：{}，limit：{}", postId, limit);

        if (limit == null || limit <= 0) {
            limit = 10;
        }

        ItemPost currentPost = itemPostMapper.selectById(postId);
        if (currentPost == null) {
            logger.warn("未找到对应的物品信息，postId：{}", postId);
            return new MatchResponse();
        }

        String targetType = "LOST".equals(currentPost.getType()) ? "FOUND" : "LOST";

        QueryWrapper<ItemPost> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", targetType);
        queryWrapper.eq("status", "PUBLISHED");
        queryWrapper.orderByDesc("created_at");
        queryWrapper.last("LIMIT 50");

        List<ItemPost> candidatePosts = itemPostMapper.selectList(queryWrapper);

        List<MatchResponse.MatchItem> matchItems = new ArrayList<>();

        for (ItemPost candidate : candidatePosts) {
            if (candidate.getId().equals(postId)) {
                continue;
            }

            MatchResult matchResult = calculateMatchScore(currentPost, candidate);

            if (matchResult.score >= 30) {
                MatchResponse.MatchItem item = new MatchResponse.MatchItem();
                item.setPostId(candidate.getId());
                item.setType(candidate.getType());
                item.setItemName(candidate.getItemName());
                item.setMatchScore(matchResult.score);
                item.setMatchReasons(matchResult.reasons);
                matchItems.add(item);
            }
        }

        matchItems.sort((a, b) -> b.getMatchScore().compareTo(a.getMatchScore()));
        List<MatchResponse.MatchItem> topMatches = matchItems.stream()
                .limit(limit)
                .collect(Collectors.toList());

        logger.info("找到{}个匹配项", topMatches.size());

        MatchResponse response = new MatchResponse();
        response.setMatches(topMatches);
        return response;
    }

    @Override
    public List<String> generateTags(String imageUrl) {
        logger.info("开始生成图片标签");
        List<String> tags = new ArrayList<>();

        try {
            byte[] imageBytes = null;

            // 判断是base64还是文件路径
            if (imageUrl != null && imageUrl.startsWith("data:image")) {
                // 处理base64
                String base64Data = imageUrl.substring(imageUrl.indexOf(",") + 1);
                imageBytes = Base64.getDecoder().decode(base64Data);
            } else {
                // 从本地文件系统读取图片
                String fileName = imageUrl.startsWith("/uploads/")
                        ? imageUrl.substring("/uploads/".length())
                        : imageUrl;
                File imageFile = uploadPathProvider.getUploadPath().resolve(fileName).toFile();
                if (!imageFile.exists()) {
                    logger.warn("图片文件不存在：{}", imageFile.getAbsolutePath());
                    return tags;
                }
                imageBytes = Files.readAllBytes(imageFile.toPath());
            }

            // 调用百度AI识别
            String objectResult = baiduAIService.recognizeImage(imageBytes);
            if (objectResult != null && !objectResult.isEmpty() && !objectResult.startsWith("未识别")
                    && !objectResult.startsWith("识别失败")) {
                String[] parts = objectResult.split(", ");
                for (String part : parts) {
                    if (part.contains("(")) {
                        String keyword = part.substring(0, part.indexOf("(")).trim();
                        tags.add(keyword);
                    }
                }
            }

            // 调用百度AI OCR
            String ocrResult = baiduAIService.recognizeText(imageBytes);
            if (ocrResult != null && !ocrResult.isEmpty() && !ocrResult.startsWith("未识别")
                    && !ocrResult.startsWith("识别失败")) {
                String[] words = ocrResult.split(" ");
                for (String word : words) {
                    if (!word.isEmpty()) {
                        tags.add(word);
                    }
                }
            }

            logger.info("生成标签完成，标签数：{}", tags.size());
            return tags;

        } catch (Exception e) {
            logger.error("生成标签失败：{}", e.getMessage(), e);
            return tags;
        }
    }

    @Override
    public List<ItemPost> findMatchedItems(String imageUrl, String type) {
        logger.info("开始查找匹配物品，类型：{}", type);
        List<String> keywords = generateTags(imageUrl);

        if (keywords.isEmpty()) {
            logger.info("未识别到关键词，无法匹配");
            return List.of();
        }

        return searchMatchedItems(keywords, type);
    }

    private List<ItemPost> searchMatchedItems(List<String> keywords, String type) {
        // 反向搜索：如果发布的是拾物，搜索失物
        String targetType = "LOST".equals(type) ? "FOUND" : "LOST";

        QueryWrapper<ItemPost> wrapper = new QueryWrapper<>();
        wrapper.eq("type", targetType);
        wrapper.eq("status", "PUBLISHED");

        if (!keywords.isEmpty()) {
            wrapper.and(w -> {
                for (String keyword : keywords) {
                    w.or(w2 -> w2.like("item_name", keyword)
                            .or()
                            .like("description", keyword));
                }
            });
        }

        wrapper.orderByDesc("created_at");
        wrapper.last("LIMIT 5");

        List<ItemPost> items = itemPostMapper.selectList(wrapper);
        logger.info("找到{}个匹配物品", items.size());
        return items;
    }

    @Override
    public void matchFoundItem(ItemPost foundItem) {
        logger.info("开始处理拾物匹配，物品ID：{}", foundItem.getId());

        // 暂时跳过图片处理，直接基于文本信息进行匹配
        logger.info("跳过图片处理，基于文本信息进行匹配");

        // 基于物品名称和描述生成关键词
        List<String> keywords = new ArrayList<>();
        if (foundItem.getItemName() != null) {
            keywords.add(foundItem.getItemName());
        }
        if (foundItem.getDescription() != null) {
            keywords.add(foundItem.getDescription());
        }
        if (foundItem.getCategory() != null) {
            keywords.add(foundItem.getCategory());
        }
        if (keywords.isEmpty()) {
            logger.info("未识别到关键词，无法进行匹配");
            return;
        }

        // 搜索匹配的失物
        String targetType = "LOST";
        QueryWrapper<ItemPost> wrapper = new QueryWrapper<>();
        wrapper.eq("type", targetType);
        wrapper.eq("status", "PUBLISHED");
        wrapper.and(w -> {
            for (String keyword : keywords) {
                w.or(w2 -> w2.like("item_name", keyword)
                        .or()
                        .like("description", keyword)
                        .or()
                        .like("category", keyword));
            }
        });
        wrapper.orderByDesc("created_at");
        wrapper.last("LIMIT 10");

        List<ItemPost> lostItems = itemPostMapper.selectList(wrapper);
        logger.info("找到{}个候选失物", lostItems.size());

        // 计算每个失物的匹配度
        for (ItemPost lostItem : lostItems) {
            // 排除自己
            if (lostItem.getUserId().equals(foundItem.getUserId())) {
                continue;
            }

            // 计算匹配度
            MatchResult matchResult = calculateMatchScore(lostItem, foundItem);
            int scorePercent = Math.min(100, matchResult.score);

            logger.info("失物 {} 与拾物 {} 的匹配度：{}%", lostItem.getId(), foundItem.getId(), scorePercent);

            // 高匹配度（>70%）通知
            if (scorePercent > 70) {
                String content = "您发布的【" + lostItem.getItemName() + "】与新发布的拾物匹配度达"
                        + scorePercent + "%，可能是您丢失的物品，快去查看！";
                notificationService.sendNotification(
                        lostItem.getUserId(),
                        "HIGH_MATCH",
                        "高匹配度提醒",
                        content);
                logger.info("已发送高匹配度通知给用户 {}", lostItem.getUserId());
            }
        }
    }

    private RecognitionAnalyzeResponse.ObjectResult buildObjectResult(String objectText) {
        RecognitionAnalyzeResponse.ObjectResult result = new RecognitionAnalyzeResponse.ObjectResult();
        List<RecognitionAnalyzeResponse.RecognitionItem> items = new ArrayList<>();

        if (objectText != null && !objectText.isEmpty() && !objectText.startsWith("未识别")
                && !objectText.startsWith("识别失败")) {
            String[] parts = objectText.split(", ");
            for (String part : parts) {
                if (part.contains("(")) {
                    RecognitionAnalyzeResponse.RecognitionItem item = new RecognitionAnalyzeResponse.RecognitionItem();
                    item.setKeyword(part.substring(0, part.indexOf("(")).trim());
                    String scoreStr = part.substring(part.indexOf("(") + 1, part.indexOf(")")).replace("%", "");
                    item.setScore(Double.parseDouble(scoreStr));
                    item.setCategory(categorizeKeyword(item.getKeyword()));
                    items.add(item);
                }
            }
        }

        result.setItems(items);
        return result;
    }

    private RecognitionAnalyzeResponse.OcrResult buildOcrResult(String ocrText) {
        RecognitionAnalyzeResponse.OcrResult result = new RecognitionAnalyzeResponse.OcrResult();
        List<String> words = new ArrayList<>();

        if (ocrText != null && !ocrText.isEmpty() && !ocrText.startsWith("未识别") && !ocrText.startsWith("识别失败")) {
            words.addAll(Arrays.asList(ocrText.split(" ")));
        }

        result.setWords(words);
        return result;
    }

    private RecognitionAnalyzeResponse.Suggestions buildSuggestions(RecognitionAnalyzeResponse response,
            String fullText) {
        RecognitionAnalyzeResponse.Suggestions suggestions = new RecognitionAnalyzeResponse.Suggestions();

        String category = "其他";
        StringBuilder description = new StringBuilder();

        if (response.getObjectResult() != null && response.getObjectResult().getItems() != null
                && !response.getObjectResult().getItems().isEmpty()) {
            RecognitionAnalyzeResponse.RecognitionItem topItem = response.getObjectResult().getItems().get(0);
            category = topItem.getCategory();
            description.append(topItem.getKeyword());
        }

        if (response.getOcrResult() != null && response.getOcrResult().getWords() != null
                && !response.getOcrResult().getWords().isEmpty()) {
            if (description.length() > 0) {
                description.append("，识别到文字：");
            }
            description.append(String.join("、", response.getOcrResult().getWords()));
        }

        suggestions.setCategory(category);
        suggestions.setDescription(description.toString());

        return suggestions;
    }

    private RecognitionAnalyzeResponse.ImageFeature buildImageFeature(byte[] imageBytes) {
        RecognitionAnalyzeResponse.ImageFeature feature = new RecognitionAnalyzeResponse.ImageFeature();

        try {
            String color = baiduAIService.extractColor(imageBytes);
            String shape = baiduAIService.detectShape(imageBytes);

            feature.setColor(color);
            feature.setShape(shape);

            logger.info("图像特征提取完成，颜色：{}，形状：{}", color, shape);

        } catch (Exception e) {
            logger.error("图像特征提取失败：{}", e.getMessage());
            feature.setColor("");
            feature.setShape("");
        }

        return feature;
    }

    private String categorizeKeyword(String keyword) {
        Map<String, List<String>> categoryKeywords = new HashMap<>();
        categoryKeywords.put("电子产品",
                Arrays.asList("手机", "电脑", "平板", "耳机", "充电器", "iPhone", "iPad", "MacBook", "AirPods", "U盘"));
        categoryKeywords.put("生活用品", Arrays.asList("水杯", "雨伞", "眼镜", "钥匙", "钱包", "背包", "保温杯", "雨伞"));
        categoryKeywords.put("学习用品", Arrays.asList("书", "笔记本", "笔", "书包", "课本", "教材", "文具"));
        categoryKeywords.put("证件", Arrays.asList("身份证", "校园卡", "学生证", "银行卡", "驾照", "卡"));
        categoryKeywords.put("衣物", Arrays.asList("衣服", "裤子", "裙子", "外套", "帽子", "围巾", "手套"));
        categoryKeywords.put("箱包", Arrays.asList("行李箱", "背包", "手提包", "钱包", "挎包"));

        for (Map.Entry<String, List<String>> entry : categoryKeywords.entrySet()) {
            for (String kw : entry.getValue()) {
                if (keyword.contains(kw) || kw.contains(keyword)) {
                    return entry.getKey();
                }
            }
        }

        return "其他";
    }

    private MatchResult calculateMatchScore(ItemPost lost, ItemPost found) {
        int score = 0;
        List<String> reasons = new ArrayList<>();

        String lostCategory = lost.getCategory();
        String foundCategory = found.getCategory();
        if (lostCategory != null && foundCategory != null
                && lostCategory.equals(foundCategory)) {
            score += 40;
            reasons.add("类别相同：" + lostCategory);
        }

        String lostLocation = lost.getLocation() != null ? lost.getLocation() : "";
        String foundLocation = found.getLocation() != null ? found.getLocation() : "";

        if (lostLocation.equals(foundLocation)) {
            score += 30;
            reasons.add("地点相同：" + lostLocation);
        } else if (lostLocation.contains(foundLocation) || foundLocation.contains(lostLocation)) {
            score += 20;
            reasons.add("地点包含关系");
        } else if (isSameBuilding(lostLocation, foundLocation)) {
            score += 15;
            reasons.add("同一建筑");
        } else {
            score += 5;
            reasons.add("不同地点");
        }

        LocalDateTime lostTime = lost.getEventTime();
        LocalDateTime foundTime = found.getEventTime();
        if (lostTime != null && foundTime != null) {
            long daysDiff = Math.abs(Duration.between(lostTime, foundTime).toDays());
            if (daysDiff == 0) {
                score += 20;
                reasons.add("时间相同");
            } else if (daysDiff <= 3) {
                score += 15;
                reasons.add("3天内");
            } else if (daysDiff <= 7) {
                score += 10;
                reasons.add("7天内");
            } else {
                score += 5;
                reasons.add("7天以上");
            }
        }

        String lostName = lost.getItemName() != null ? lost.getItemName().toLowerCase() : "";
        String foundName = found.getItemName() != null ? found.getItemName().toLowerCase() : "";

        if (lostName.contains(foundName) || foundName.contains(lostName)) {
            score += 10;
            reasons.add("名称相似");
        } else if (calculateSimilarity(lostName, foundName) > 0.5) {
            score += 5;
            reasons.add("名称部分相似");
        }

        return new MatchResult(score, reasons);
    }

    private boolean isSameBuilding(String loc1, String loc2) {
        if (loc1 == null || loc2 == null) {
            return false;
        }

        String[] keywords = { "图书馆", "教学楼", "食堂", "宿舍", "操场", "体育馆", "行政楼", "实验楼" };
        for (String keyword : keywords) {
            if ((loc1.contains(keyword) && loc2.contains(keyword))) {
                return true;
            }
        }
        return false;
    }

    private double calculateSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null || s1.isEmpty() || s2.isEmpty()) {
            return 0.0;
        }

        s1 = s1.replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5]", "");
        s2 = s2.replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5]", "");

        Set<Character> set1 = new HashSet<>();
        for (char c : s1.toCharArray()) {
            set1.add(c);
        }

        Set<Character> set2 = new HashSet<>();
        for (char c : s2.toCharArray()) {
            set2.add(c);
        }

        Set<Character> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        return (double) intersection.size() / Math.max(set1.size(), set2.size());
    }

    private static class MatchResult {
        int score;
        List<String> reasons;

        MatchResult(int score, List<String> reasons) {
            this.score = score;
            this.reasons = reasons;
        }
    }
}
