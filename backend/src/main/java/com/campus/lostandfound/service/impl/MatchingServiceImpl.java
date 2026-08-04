package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.service.MatchingService;
import com.campus.lostandfound.service.NotificationService;
import com.campus.lostandfound.service.PostService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 智能匹配服务实现。
 */
@Service
public class MatchingServiceImpl implements MatchingService {

    private final PostService postService;
    private final NotificationService notificationService;
    private final ItemPostMapper itemPostMapper;

    public MatchingServiceImpl(PostService postService, NotificationService notificationService, ItemPostMapper itemPostMapper) {
        this.postService = postService;
        this.notificationService = notificationService;
        this.itemPostMapper = itemPostMapper;
    }

    @Override
    public int calculateMatchScore(ItemPost lostItem, ItemPost foundItem) {
        if (lostItem == null || foundItem == null) {
            return 0;
        }

        if (!((lostItem.getType().equals("LOST") && foundItem.getType().equals("FOUND")) ||
                (lostItem.getType().equals("FOUND") && foundItem.getType().equals("LOST")))) {
            return 0;
        }

        int score = 0;

        // 1. 分类一致性（20分）
        if (lostItem.getCategory() != null && foundItem.getCategory() != null &&
                lostItem.getCategory().equals(foundItem.getCategory())) {
            score += 20;
        }

        // 2. 文本相似度（25分）
        int textScore = calculateTextSimilarity(
                lostItem.getItemName() + " " + lostItem.getDescription(),
                foundItem.getItemName() + " " + foundItem.getDescription());
        score += (textScore * 25 / 100);

        // 3. 颜色匹配（15分）
        int colorScore = calculateColorSimilarity(lostItem.getColor(), foundItem.getColor());
        score += colorScore;

        // 4. 形状匹配（15分）
        int shapeScore = calculateShapeSimilarity(lostItem.getShape(), foundItem.getShape());
        score += shapeScore;

        // 5. 尺寸匹配（15分）
        int dimensionScore = calculateDimensionSimilarity(lostItem.getDimensions(), foundItem.getDimensions());
        score += dimensionScore;

        // 6. 时间接近度（5分）
        int timeScore = calculateTimeSimilarity(lostItem.getCreatedAt(), foundItem.getCreatedAt());
        score += (timeScore * 5 / 100);

        // 7. 地点相似度（5分）
        int locationScore = calculateLocationSimilarity(lostItem.getLocation(), foundItem.getLocation());
        score += (locationScore * 5 / 100);

        return Math.min(score, 100);
    }

    private int calculateColorSimilarity(String color1, String color2) {
        if (color1 == null || color2 == null || color1.isEmpty() || color2.isEmpty()) {
            return 0;
        }

        if (color1.equals(color2)) {
            return 15;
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
                return 10;
            }
        }

        return 0;
    }

    private int calculateShapeSimilarity(String shape1, String shape2) {
        if (shape1 == null || shape2 == null || shape1.isEmpty() || shape2.isEmpty()) {
            return 0;
        }

        if (shape1.equals(shape2)) {
            return 15;
        }

        String[][] shapeGroups = {
            {"方形", "正方形"},
            {"长方形", "矩形"},
            {"长条形", "条形"},
            {"竖长方形", "竖矩形"},
            {"竖长条形", "竖条形"},
            {"圆形", "椭圆形", "圆形"},
            {"不规则"}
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
                return 10;
            }
        }

        return 0;
    }

    private int calculateDimensionSimilarity(String dimensions1, String dimensions2) {
        if (dimensions1 == null || dimensions2 == null || dimensions1.isEmpty() || dimensions2.isEmpty()) {
            return 0;
        }

        double[] dims1 = parseDimensions(dimensions1);
        double[] dims2 = parseDimensions(dimensions2);

        if (dims1.length == 0 || dims2.length == 0) {
            return 0;
        }

        double maxDiff = 0;
        int count = Math.min(dims1.length, dims2.length);

        for (int i = 0; i < count; i++) {
            if (dims1[i] > 0 && dims2[i] > 0) {
                double diff = Math.abs(dims1[i] - dims2[i]) / Math.max(dims1[i], dims2[i]);
                maxDiff = Math.max(maxDiff, diff);
            }
        }

        if (maxDiff <= 0.1) {
            return 15;
        } else if (maxDiff <= 0.2) {
            return 10;
        } else if (maxDiff <= 0.3) {
            return 5;
        }

        return 0;
    }

    private double[] parseDimensions(String dimensions) {
        try {
            String[] parts = dimensions.toLowerCase().replace("cm", "").replace("毫米", "").replace("mm", "").trim().split("[x×*×]");
            double[] result = new double[parts.length];
            for (int i = 0; i < parts.length; i++) {
                result[i] = Double.parseDouble(parts[i].trim());
            }
            return result;
        } catch (Exception e) {
            return new double[0];
        }
    }

    @Override
    public List<Map<String, Object>> findMatchesForLostItem(ItemPost lostItem) {
        List<Map<String, Object>> matches = new ArrayList<>();

        // 这里应该调用PostService的方法获取所有已发布的物品
        // 为了简化，暂时返回空列表
        // 实际实现时，需要查询数据库中的所有物品并计算匹配度

        return matches;
    }

    @Override
    public void processNewLostItem(ItemPost lostItem) {
        // 查找匹配的拾物
        List<Map<String, Object>> matches = findMatchesForLostItem(lostItem);

        // 发送通知给失物发布者
        for (Map<String, Object> match : matches) {
            ItemPost foundItem = (ItemPost) match.get("item");
            int score = (int) match.get("score");

            if (score >= 80) { // 匹配度超过80%才推送
                String title = "找到匹配的拾物！";
                String content = "您发布的失物\"" + lostItem.getItemName() + "\"有匹配的拾物信息，匹配度：" + score + "%";
                notificationService.sendNotification(lostItem.getUserId(), "MATCH", title, content);
            }
        }
    }

    @Override
    public void processNewFoundItem(ItemPost foundItem) {
        // 查找匹配的失物
        // 实现逻辑类似processNewLostItem
    }

    /**
     * 计算文本相似度（简单的余弦相似度）
     */
    private int calculateTextSimilarity(String text1, String text2) {
        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) {
            return 0;
        }

        // 简单实现：计算共同词的比例
        String[] words1 = text1.toLowerCase().split("\\s+");
        String[] words2 = text2.toLowerCase().split("\\s+");

        int commonWords = 0;
        for (String word1 : words1) {
            for (String word2 : words2) {
                if (word1.equals(word2)) {
                    commonWords++;
                    break;
                }
            }
        }

        int totalWords = words1.length + words2.length - commonWords;
        return totalWords > 0 ? (commonWords * 100 / totalWords) : 0;
    }

    /**
     * 计算时间接近度
     */
    private int calculateTimeSimilarity(LocalDateTime time1, LocalDateTime time2) {
        if (time1 == null || time2 == null) {
            return 0;
        }

        Duration duration = Duration.between(time1, time2);
        long hours = Math.abs(duration.toHours());

        // 24小时内相似度最高，超过72小时相似度为0
        if (hours <= 24) {
            return 100;
        } else if (hours <= 72) {
            return 100 - (int) ((hours - 24) * 100 / 48);
        } else {
            return 0;
        }
    }

    /**
     * 计算地点相似度
     */
    private int calculateLocationSimilarity(String location1, String location2) {
        if (location1 == null || location2 == null || location1.isEmpty() || location2.isEmpty()) {
            return 0;
        }

        // 简单实现：检查地点是否包含相同的关键词
        String[] keywords = { "图书馆", "教学楼", "操场", "食堂", "宿舍", "实验室", "体育馆" };
        int commonKeywords = 0;

        for (String keyword : keywords) {
            if (location1.contains(keyword) && location2.contains(keyword)) {
                commonKeywords++;
            }
        }

        return commonKeywords * 25; // 最多4个关键词，满分100
    }

    @Override
    public List<Map<String, Object>> getUserMatches(Long userId) {
        List<Map<String, Object>> result = new ArrayList<>();

        // 获取用户发布的所有物品
        LambdaQueryWrapper<ItemPost> userPostsWrapper = new LambdaQueryWrapper<>();
        userPostsWrapper.eq(ItemPost::getUserId, userId)
                .eq(ItemPost::getStatus, "PUBLISHED");
        List<ItemPost> userPosts = itemPostMapper.selectList(userPostsWrapper);

        // 获取所有其他用户发布的物品
        LambdaQueryWrapper<ItemPost> otherPostsWrapper = new LambdaQueryWrapper<>();
        otherPostsWrapper.ne(ItemPost::getUserId, userId)
                .eq(ItemPost::getStatus, "PUBLISHED");
        List<ItemPost> otherPosts = itemPostMapper.selectList(otherPostsWrapper);

        // 为用户的每个物品查找匹配
        for (ItemPost userPost : userPosts) {
            List<Map<String, Object>> matches = new ArrayList<>();

            for (ItemPost otherPost : otherPosts) {
                // 失物匹配拾物，拾物匹配失物
                if ((userPost.getType().equals("LOST") && otherPost.getType().equals("FOUND")) ||
                        (userPost.getType().equals("FOUND") && otherPost.getType().equals("LOST"))) {
                    int score;
                    if (userPost.getType().equals("LOST")) {
                        score = calculateMatchScore(userPost, otherPost);
                    } else {
                        score = calculateMatchScore(otherPost, userPost);
                    }

                    if (score >= 50) { // 匹配度超过50%才显示
                        Map<String, Object> match = new HashMap<>();
                        match.put("item", otherPost);
                        match.put("score", score);
                        matches.add(match);
                    }
                }
            }

            // 按匹配度排序
            matches.sort((a, b) -> {
                int scoreA = (int) a.get("score");
                int scoreB = (int) b.get("score");
                return Integer.compare(scoreB, scoreA);
            });

            if (!matches.isEmpty()) {
                Map<String, Object> userPostMatch = new HashMap<>();
                userPostMatch.put("userPost", userPost);
                userPostMatch.put("matches", matches);
                result.add(userPostMatch);
            }
        }

        return result;
    }
}