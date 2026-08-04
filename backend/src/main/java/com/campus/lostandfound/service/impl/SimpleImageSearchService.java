package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.PostImage;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.mapper.PostImageMapper;
import com.campus.lostandfound.config.UploadPathProvider;
import com.campus.lostandfound.service.BaiduAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SimpleImageSearchService {

    @Autowired
    private PostImageMapper postImageMapper;

    @Autowired
    private ItemPostMapper itemPostMapper;

    @Autowired
    private BaiduAIService baiduAIService;

    @Autowired
    private UploadPathProvider uploadPathProvider;

    public List<Map<String, Object>> searchSimilarImages(MultipartFile uploadedFile) {
        System.out.println("【智能图片搜索】开始搜索...");
        List<Map<String, Object>> results = new ArrayList<>();

        try {
            byte[] imageBytes = uploadedFile.getBytes();
            
            // 1. 计算上传图片的感知哈希值
            String uploadedHash = calculatePerceptualHash(imageBytes);
            System.out.println("【智能图片搜索】上传图片哈希值: " + uploadedHash);

            // 2. 先用百度AI识别图片内容
            System.out.println("【智能图片搜索】调用百度AI识别图片...");
            String recognitionResult = baiduAIService.recognizeImageContent(imageBytes);
            System.out.println("【智能图片搜索】识别结果: " + recognitionResult);

            // 3. 提取识别到的关键词
            List<String> keywords = extractKeywords(recognitionResult);
            System.out.println("【智能图片搜索】提取关键词: " + keywords);

            // 4. 基于感知哈希和关键词搜索相似物品
            results = searchByPerceptualHash(uploadedHash, keywords);

            System.out.println("【智能图片搜索】找到 " + results.size() + " 个结果");

        } catch (Exception e) {
            System.out.println("【智能图片搜索】搜索失败: " + e.getMessage());
            e.printStackTrace();
            // 出错时也返回最近发布的物品
            results = searchByRecent();
        }

        return results;
    }

    private List<String> extractKeywords(String recognitionResult) {
        List<String> keywords = new ArrayList<>();
        
        if (recognitionResult == null || recognitionResult.isEmpty()) {
            return keywords;
        }

        String[] parts = recognitionResult.split(",|、| ");
        for (String part : parts) {
            part = part.trim();
            if (part.length() > 1 && !part.contains("识别") && !part.contains("未")) {
                if (part.contains("(")) {
                    part = part.substring(0, part.indexOf("(")).trim();
                }
                if (part.length() > 1) {
                    keywords.add(part);
                }
            }
        }

        return keywords;
    }

    private String calculatePerceptualHash(byte[] imageBytes) {
        try (InputStream is = new java.io.ByteArrayInputStream(imageBytes)) {
            BufferedImage image = ImageIO.read(is);
            
            if (image == null) {
                return "";
            }

            int width = 32;
            int height = 32;
            
            BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = scaled.createGraphics();
            g.drawImage(image, 0, 0, width, height, null);
            g.dispose();

            BufferedImage grayImage = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
            g = grayImage.createGraphics();
            g.drawImage(scaled, 0, 0, null);
            g.dispose();

            int total = 0;
            int[][] pixels = new int[width][height];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    pixels[x][y] = grayImage.getRGB(x, y) & 0xFF;
                    total += pixels[x][y];
                }
            }

            double average = (double) total / (width * height);

            StringBuilder hash = new StringBuilder();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (pixels[x][y] > average) {
                        hash.append("1");
                    } else {
                        hash.append("0");
                    }
                }
            }

            return hash.toString();
        } catch (Exception e) {
            System.out.println("【感知哈希】计算失败: " + e.getMessage());
            return "";
        }
    }

    private int hammingDistance(String hash1, String hash2) {
        if (hash1 == null || hash2 == null || hash1.length() != hash2.length()) {
            return Integer.MAX_VALUE;
        }
        
        int distance = 0;
        for (int i = 0; i < hash1.length(); i++) {
            if (hash1.charAt(i) != hash2.charAt(i)) {
                distance++;
            }
        }
        return distance;
    }

    private int calculateImageSimilarity(String hash1, String hash2) {
        if (hash1 == null || hash2 == null || hash1.isEmpty() || hash2.isEmpty()) {
            return 0;
        }

        int distance = hammingDistance(hash1, hash2);
        int maxDistance = hash1.length();
        
        double similarity = 1.0 - (double) distance / maxDistance;
        return (int) (similarity * 100);
    }

    private List<Map<String, Object>> searchByPerceptualHash(String uploadedHash, List<String> keywords) {
        List<Map<String, Object>> results = new ArrayList<>();
        boolean hasKnownCategory = false;

        List<ItemPost> allPosts = itemPostMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ItemPost>()
                .eq("status", "PUBLISHED")
                .orderByDesc("created_at")
        );

        System.out.println("【智能图片搜索】数据库中有 " + allPosts.size() + " 个已发布物品");

        Map<String, String[]> categoryGroups = new HashMap<>();
        categoryGroups.put("风扇", new String[]{"风扇", "落地扇", "台扇", "电扇", "电风扇"});
        categoryGroups.put("手机", new String[]{"手机", "电话", "iPhone", "华为", "小米"});
        categoryGroups.put("雨伞", new String[]{"雨伞", "伞", "遮阳伞", "雨具"});
        categoryGroups.put("电熨斗", new String[]{"电熨斗", "熨斗"});
        categoryGroups.put("剪刀", new String[]{"剪刀", "剪子"});
        categoryGroups.put("耳机", new String[]{"耳机", "耳麦", "耳塞"});
        categoryGroups.put("水杯", new String[]{"水杯", "保温杯", "水瓶", "水壶"});
        categoryGroups.put("眼镜", new String[]{"眼镜", "墨镜", "太阳镜"});
        categoryGroups.put("钱包", new String[]{"钱包", "皮夹"});
        categoryGroups.put("钥匙", new String[]{"钥匙", "钥匙串"});

        for (Map.Entry<String, String[]> entry : categoryGroups.entrySet()) {
            for (String keyword : keywords) {
                String lowerKeyword = keyword.toLowerCase();
                for (String groupWord : entry.getValue()) {
                    if (lowerKeyword.contains(groupWord.toLowerCase())) {
                        hasKnownCategory = true;
                        break;
                    }
                }
                if (hasKnownCategory) break;
            }
            if (hasKnownCategory) break;
        }

        for (ItemPost post : allPosts) {
            int score = 0;
            int imageSimilarity = 0;
            
            List<PostImage> images = postImageMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<PostImage>()
                    .eq("post_id", post.getId())
                    .orderByAsc("sort_order")
                    .last("LIMIT 1")
            );

            if (!images.isEmpty() && images.get(0).getImageUrl() != null) {
                try {
                    String imagePath = images.get(0).getImageUrl();
                    if (!imagePath.startsWith("/uploads/")) {
                        imagePath = "/uploads/" + imagePath;
                    }
                    
                    String fileName = imagePath.substring("/uploads/".length());
                    File imageFile = uploadPathProvider.getUploadPath().resolve(fileName).toFile();
                    
                    if (imageFile.exists()) {
                        byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
                        String postHash = calculatePerceptualHash(imageBytes);
                        imageSimilarity = calculateImageSimilarity(uploadedHash, postHash);
                        System.out.println("【智能图片搜索】物品ID:" + post.getId() + ", 图片相似度: " + imageSimilarity + "%");
                    }
                } catch (Exception e) {
                    System.out.println("【智能图片搜索】读取图片失败: " + e.getMessage());
                }
            }

            if (keywords.isEmpty()) {
                score = imageSimilarity;
            } else {
                boolean isTextRelevant = isTextRelevant(post, keywords);
                
                if (!isTextRelevant) {
                    System.out.println("【智能图片搜索】物品ID:" + post.getId() + ", 文本不相关，跳过");
                    continue;
                }

                int keywordScore = calculateKeywordScore(post, keywords);

                score = (int) (keywordScore * 0.35 + imageSimilarity * 0.65);
            }

            if (score >= 50) {
                String imageUrl = !images.isEmpty() ? images.get(0).getImageUrl() : null;
                if (imageUrl != null && !imageUrl.startsWith("/uploads/")) {
                    imageUrl = "/uploads/" + imageUrl;
                }
                
                Map<String, Object> result = new HashMap<>();
                result.put("imageUrl", imageUrl);
                result.put("itemId", post.getId());
                result.put("itemName", post.getItemName());
                result.put("category", post.getCategory());
                result.put("similarity", (double) score / 100.0); // 综合匹配度
                result.put("imageSimilarity", (double) imageSimilarity / 100.0); // 纯图片相似度
                result.put("item", post);
                result.put("matchScore", score);
                results.add(result);
            }
        }

        results.sort((a, b) -> Integer.compare((Integer) b.get("matchScore"), (Integer) a.get("matchScore")));

        if (!hasKnownCategory && keywords.size() >= 1) {
            String mainKeyword = keywords.get(0);
            boolean hasAnyMatch = false;
            
            for (Map<String, Object> result : results) {
                String itemName = (String) result.get("itemName");
                String category = (String) result.get("category");
                
                if ((itemName != null && itemName.toLowerCase().contains(mainKeyword.toLowerCase())) ||
                    (category != null && category.toLowerCase().contains(mainKeyword.toLowerCase()))) {
                    hasAnyMatch = true;
                    break;
                }
            }
            
            if (!hasAnyMatch) {
                System.out.println("【智能图片搜索】识别到未知分类且无匹配结果，返回空列表");
                return new ArrayList<>();
            }
        }

        return results.size() > 10 ? results.subList(0, 10) : results;
    }

    private boolean isTextRelevant(ItemPost post, List<String> keywords) {
        String itemName = post.getItemName() != null ? post.getItemName().toLowerCase() : "";
        String category = post.getCategory() != null ? post.getCategory().toLowerCase() : "";

        Map<String, String[]> categoryGroups = new HashMap<>();
        categoryGroups.put("风扇", new String[]{"风扇", "落地扇", "台扇", "电扇", "电风扇"});
        categoryGroups.put("手机", new String[]{"手机", "电话", "iPhone", "华为", "小米"});
        categoryGroups.put("雨伞", new String[]{"雨伞", "伞", "遮阳伞", "雨具"});
        categoryGroups.put("电熨斗", new String[]{"电熨斗", "熨斗"});
        categoryGroups.put("剪刀", new String[]{"剪刀", "剪子"});
        categoryGroups.put("耳机", new String[]{"耳机", "耳麦", "耳塞"});

        String uploadedCategory = null;
        for (Map.Entry<String, String[]> entry : categoryGroups.entrySet()) {
            for (String keyword : keywords) {
                String lowerKeyword = keyword.toLowerCase();
                for (String groupWord : entry.getValue()) {
                    if (lowerKeyword.contains(groupWord.toLowerCase())) {
                        uploadedCategory = entry.getKey();
                        break;
                    }
                }
                if (uploadedCategory != null) break;
            }
            if (uploadedCategory != null) break;
        }

        if (uploadedCategory != null) {
            String[] sameCategoryWords = categoryGroups.get(uploadedCategory);
            
            for (String word : sameCategoryWords) {
                if (itemName.contains(word.toLowerCase()) || category.contains(word.toLowerCase())) {
                    return true;
                }
            }
            
            return false;
        }

        for (String keyword : keywords) {
            String lowerKeyword = keyword.toLowerCase();
            if (itemName.contains(lowerKeyword) || category.contains(lowerKeyword)) {
                return true;
            }
        }

        return true;
    }

    private int calculateKeywordScore(ItemPost post, List<String> keywords) {
        int score = 0;
        String itemName = post.getItemName() != null ? post.getItemName().toLowerCase() : "";
        
        for (String keyword : keywords) {
            String lowerKeyword = keyword.toLowerCase();
            if (itemName.contains(lowerKeyword)) {
                score += 40;
                break;
            }
        }

        if (post.getCategory() != null) {
            String category = post.getCategory().toLowerCase();
            for (String keyword : keywords) {
                String lowerKeyword = keyword.toLowerCase();
                if (category.contains(lowerKeyword) || lowerKeyword.contains(category)) {
                    score += 25;
                    break;
                }
            }
        }

        if (post.getDescription() != null) {
            String description = post.getDescription().toLowerCase();
            for (String keyword : keywords) {
                String lowerKeyword = keyword.toLowerCase();
                if (description.contains(lowerKeyword)) {
                    score += 15;
                    break;
                }
            }
        }

        return Math.min(score, 80);
    }

    private List<Map<String, Object>> searchByMultiFeatures(List<String> keywords, String uploadedColor, String uploadedShape) {
        List<Map<String, Object>> results = new ArrayList<>();

        // 查询所有已发布的物品
        List<ItemPost> allPosts = itemPostMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ItemPost>()
                .eq("status", "PUBLISHED")
                .orderByDesc("created_at")
        );

        System.out.println("【智能图片搜索】数据库中有 " + allPosts.size() + " 个已发布物品");

        // 为每个物品计算匹配分数
        for (ItemPost post : allPosts) {
            int score = calculateMultiFeatureMatchScore(post, keywords, uploadedColor, uploadedShape);
            if (score > 0) {
                // 获取该物品的第一张图片
                List<PostImage> images = postImageMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<PostImage>()
                        .eq("post_id", post.getId())
                        .orderByAsc("sort_order")
                        .last("LIMIT 1")
                );

                Map<String, Object> result = new HashMap<>();
                String imageUrl = !images.isEmpty() ? images.get(0).getImageUrl() : null;
                
                // 确保URL有正确的前缀
                if (imageUrl != null && !imageUrl.startsWith("/uploads/")) {
                    imageUrl = "/uploads/" + imageUrl;
                }
                
                result.put("imageUrl", imageUrl);
                result.put("itemId", post.getId());
                result.put("itemName", post.getItemName());
                result.put("category", post.getCategory());
                result.put("similarity", (double) score / 100.0); // 归一化到0-1
                result.put("item", post);
                result.put("matchScore", score);
                results.add(result);
            }
        }

        // 按匹配分数排序
        results.sort((a, b) -> Integer.compare((Integer) b.get("matchScore"), (Integer) a.get("matchScore")));

        // 返回前10个结果
        return results.size() > 10 ? results.subList(0, 10) : results;
    }

    private int calculateMultiFeatureMatchScore(ItemPost post, List<String> keywords, String uploadedColor, String uploadedShape) {
        int score = 0;
        
        if (post.getItemName() == null) {
            return 0;
        }

        String itemName = post.getItemName().toLowerCase();
        
        // 1. 物品名称匹配（30分）
        for (String keyword : keywords) {
            String lowerKeyword = keyword.toLowerCase();
            if (itemName.contains(lowerKeyword)) {
                score += 30;
                System.out.println("【智能图片搜索】名称匹配: " + keyword + " <-> " + post.getItemName());
                break;
            }
        }

        // 2. 分类匹配（20分）
        if (post.getCategory() != null) {
            String category = post.getCategory().toLowerCase();
            for (String keyword : keywords) {
                String lowerKeyword = keyword.toLowerCase();
                if (category.contains(lowerKeyword) || lowerKeyword.contains(category)) {
                    score += 20;
                    break;
                }
            }
        }

        // 3. 图片特征匹配（50分）- 直接读取图片文件进行特征提取
        String postColor = null;
        String postShape = null;
        
        try {
            // 获取物品的第一张图片
            List<PostImage> images = postImageMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<PostImage>()
                    .eq("post_id", post.getId())
                    .orderByAsc("sort_order")
                    .last("LIMIT 1")
            );
            
            if (!images.isEmpty() && images.get(0).getImageUrl() != null) {
                String imagePath = images.get(0).getImageUrl();
                if (!imagePath.startsWith("/uploads/")) {
                    imagePath = "/uploads/" + imagePath;
                }
                
                // 读取图片文件
                String fileName = imagePath.substring("/uploads/".length());
                File imageFile = uploadPathProvider.getUploadPath().resolve(fileName).toFile();
                
                if (imageFile.exists()) {
                    byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
                    
                    // 提取图片特征
                    postColor = baiduAIService.extractColor(imageBytes);
                    postShape = baiduAIService.detectShape(imageBytes);
                    System.out.println("【智能图片搜索】物品ID:" + post.getId() + " 提取特征 - 颜色: " + postColor + ", 形状: " + postShape);
                }
            }
        } catch (Exception e) {
            System.out.println("【智能图片搜索】读取图片失败: " + e.getMessage());
        }

        // 4. 颜色匹配（25分）
        if (uploadedColor != null && !uploadedColor.isEmpty() && postColor != null && !postColor.isEmpty()) {
            if (isColorSimilar(uploadedColor, postColor)) {
                score += 25;
                System.out.println("【智能图片搜索】颜色匹配: " + uploadedColor + " <-> " + postColor);
            }
        }

        // 5. 形状匹配（25分）
        if (uploadedShape != null && !uploadedShape.isEmpty() && postShape != null && !postShape.isEmpty()) {
            if (isShapeSimilar(uploadedShape, postShape)) {
                score += 25;
                System.out.println("【智能图片搜索】形状匹配: " + uploadedShape + " <-> " + postShape);
            }
        }

        return Math.min(score, 100);
    }

    private boolean isColorSimilar(String color1, String color2) {
        if (color1.equals(color2)) {
            return true;
        }
        
        String[][] colorGroups = {
            {"红色", "深红", "浅红", "粉红"},
            {"蓝色", "深蓝", "浅蓝"},
            {"绿色", "墨绿", "翠绿"},
            {"黑色", "深黑"},
            {"白色", "米白", "乳白", "象牙白"},
            {"灰色", "银色"},
            {"黄色", "金色"},
            {"紫色", "浅紫"},
            {"橙色", "深橙"},
            {"棕色", "咖啡色"}
        };

        for (String[] group : colorGroups) {
            boolean contains1 = false, contains2 = false;
            for (String color : group) {
                if (color1.contains(color) || color.contains(color1)) {
                    contains1 = true;
                }
                if (color2.contains(color) || color.contains(color2)) {
                    contains2 = true;
                }
            }
            if (contains1 && contains2) {
                return true;
            }
        }

        return false;
    }

    private boolean isShapeSimilar(String shape1, String shape2) {
        if (shape1.equals(shape2)) {
            return true;
        }
        
        String[][] shapeGroups = {
            {"方形", "正方形"},
            {"长方形", "矩形"},
            {"长条形", "条形"},
            {"竖长方形", "竖矩形"},
            {"竖长条形", "竖条形"},
            {"圆形", "椭圆形"}
        };

        for (String[] group : shapeGroups) {
            boolean contains1 = false, contains2 = false;
            for (String shape : group) {
                if (shape1.contains(shape) || shape.contains(shape1)) {
                    contains1 = true;
                }
                if (shape2.contains(shape) || shape.contains(shape2)) {
                    contains2 = true;
                }
            }
            if (contains1 && contains2) {
                return true;
            }
        }

        return false;
    }

    private List<Map<String, Object>> searchByRecent() {
        List<Map<String, Object>> results = new ArrayList<>();

        // 查询最近发布的物品
        List<ItemPost> recentPosts = itemPostMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ItemPost>()
                .eq("status", "PUBLISHED")
                .orderByDesc("created_at")
                .last("LIMIT 10")
        );

        for (ItemPost post : recentPosts) {
            // 获取该物品的第一张图片
            List<PostImage> images = postImageMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<PostImage>()
                    .eq("post_id", post.getId())
                    .orderByAsc("sort_order")
                    .last("LIMIT 1")
            );

            Map<String, Object> result = new HashMap<>();
            String imageUrl = !images.isEmpty() ? images.get(0).getImageUrl() : null;
            
            // 确保URL有正确的前缀
            if (imageUrl != null && !imageUrl.startsWith("/uploads/")) {
                imageUrl = "/uploads/" + imageUrl;
            }
            
            result.put("imageUrl", imageUrl);
            result.put("itemId", post.getId());
            result.put("itemName", post.getItemName());
            result.put("category", post.getCategory());
            result.put("similarity", 0.5); // 默认相似度
            result.put("item", post);
            results.add(result);
        }

        return results;
    }
}
