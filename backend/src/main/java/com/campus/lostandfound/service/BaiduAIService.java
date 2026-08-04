package com.campus.lostandfound.service;

import com.baidu.aip.imageclassify.AipImageClassify;
import com.baidu.aip.ocr.AipOcr;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class BaiduAIService {

    private static final Logger logger = LoggerFactory.getLogger(BaiduAIService.class);

    private final AipImageClassify aipImageClassify;
    private final AipOcr aipOcr;

    public BaiduAIService(
            @Value("${app.baidu.ai.app-id}") String appId,
            @Value("${app.baidu.ai.api-key}") String apiKey,
            @Value("${app.baidu.ai.secret-key}") String secretKey) {
        this.aipImageClassify = new AipImageClassify(appId, apiKey, secretKey);
        this.aipOcr = new AipOcr(appId, apiKey, secretKey);

        // 设置连接超时和socket超时
        aipImageClassify.setConnectionTimeoutInMillis(5000);
        aipImageClassify.setSocketTimeoutInMillis(60000);

        aipOcr.setConnectionTimeoutInMillis(5000);
        aipOcr.setSocketTimeoutInMillis(60000);

        logger.info("百度云AI服务初始化完成，AppID: {}", appId);
    }

    /**
     * 识别图片中的物体
     * 
     * @param image 图片字节数组
     * @return 识别结果
     */
    public String recognizeImage(byte[] image) {
        try {
            JSONObject result = aipImageClassify.advancedGeneral(image, new HashMap<>());
            if (result != null && result.has("result")) {
                JSONArray resultArray = result.getJSONArray("result");
                if (resultArray != null && resultArray.length() > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < Math.min(resultArray.length(), 5); i++) {
                        JSONObject item = resultArray.getJSONObject(i);
                        String keyword = item.optString("keyword", "");
                        int score = (int) (item.optDouble("score", 0) * 100);
                        if (!keyword.isEmpty()) {
                            sb.append(keyword).append("(").append(score).append("%)");
                            if (i < resultArray.length() - 1) {
                                sb.append(", ");
                            }
                        }
                    }
                    String resultStr = sb.toString();
                    logger.info("物体识别结果: {}", resultStr);
                    return resultStr;
                }
            }
            logger.warn("物体识别返回结果为空: {}", result);
            return "未识别到物体";
        } catch (Exception e) {
            logger.error("物体识别失败: {}", e.getMessage(), e);
            return "识别失败: " + e.getMessage();
        }
    }

    /**
     * 识别图片中的文字
     * 
     * @param image 图片字节数组
     * @return 识别结果
     */
    public String recognizeText(byte[] image) {
        try {
            JSONObject result = aipOcr.basicGeneral(image, new HashMap<>());
            if (result != null && result.has("words_result")) {
                JSONArray wordsArray = result.getJSONArray("words_result");
                if (wordsArray != null && wordsArray.length() > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < Math.min(wordsArray.length(), 10); i++) {
                        JSONObject item = wordsArray.getJSONObject(i);
                        String words = item.optString("words", "");
                        if (!words.isEmpty()) {
                            sb.append(words);
                            if (i < wordsArray.length() - 1) {
                                sb.append(" ");
                            }
                        }
                    }
                    String resultStr = sb.toString();
                    logger.info("文字识别结果: {}", resultStr);
                    return resultStr;
                }
            }
            logger.warn("文字识别返回结果为空: {}", result);
            return "未识别到文字";
        } catch (Exception e) {
            logger.error("文字识别失败: {}", e.getMessage(), e);
            return "识别失败: " + e.getMessage();
        }
    }

    /**
     * 图像主体检测
     * 返回主体位置和相对大小信息
     * 
     * @param image 图片字节数组
     * @return 主体检测结果JSON字符串，包含位置坐标和相对大小
     */
    public String detectObject(byte[] image) {
        try {
            JSONObject result = aipImageClassify.objectDetect(image, new HashMap<>());
            if (result != null && result.has("result")) {
                JSONArray resultArray = result.getJSONArray("result");
                if (resultArray != null && resultArray.length() > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < Math.min(resultArray.length(), 3); i++) {
                        JSONObject item = resultArray.getJSONObject(i);
                        String name = item.optString("name", "");
                        int score = (int) (item.optDouble("score", 0) * 100);
                        int left = item.optInt("left", 0);
                        int top = item.optInt("top", 0);
                        int width = item.optInt("width", 0);
                        int height = item.optInt("height", 0);
                        
                        if (!name.isEmpty()) {
                            sb.append(name).append("(").append(score).append("%)")
                              .append("[位置:").append(left).append(",").append(top)
                              .append(",尺寸:").append(width).append("x").append(height).append("]");
                            if (i < resultArray.length() - 1) {
                                sb.append(", ");
                            }
                        }
                    }
                    String resultStr = sb.toString();
                    logger.info("主体检测结果: {}", resultStr);
                    return resultStr;
                }
            }
            logger.warn("主体检测返回结果为空: {}", result);
            return "未检测到主体";
        } catch (Exception e) {
            logger.error("主体检测失败: {}", e.getMessage(), e);
            return "检测失败: " + e.getMessage();
        }
    }

    /**
     * 获取图像主体的形状特征
     * 通过主体检测结果计算长宽比来判断形状
     * 
     * @param image 图片字节数组
     * @return 形状描述（如：方形、长方形、圆形、椭圆形等）
     */
    public String detectShape(byte[] image) {
        try {
            JSONObject result = aipImageClassify.objectDetect(image, new HashMap<>());
            if (result != null && result.has("result")) {
                JSONArray resultArray = result.getJSONArray("result");
                if (resultArray != null && resultArray.length() > 0) {
                    JSONObject item = resultArray.getJSONObject(0);
                    int width = item.optInt("width", 0);
                    int height = item.optInt("height", 0);
                    
                    if (width > 0 && height > 0) {
                        double ratio = (double) width / height;
                        String shape = determineShapeByRatio(ratio);
                        logger.info("检测到形状: {}", shape);
                        return shape;
                    }
                }
            }
            return "未知形状";
        } catch (Exception e) {
            logger.error("形状检测失败: {}", e.getMessage(), e);
            return "未知形状";
        }
    }

    /**
     * 通过长宽比判断形状
     */
    private String determineShapeByRatio(double ratio) {
        if (ratio >= 0.9 && ratio <= 1.1) {
            return "方形";
        } else if (ratio > 1.1 && ratio <= 1.5) {
            return "长方形";
        } else if (ratio > 1.5) {
            return "长条形";
        } else if (ratio >= 0.67 && ratio < 0.9) {
            return "竖长方形";
        } else if (ratio < 0.67) {
            return "竖长条形";
        }
        return "不规则";
    }

    /**
     * 从图像识别结果中提取颜色信息
     * 通过分析识别到的物品名称中是否包含颜色关键词
     * 
     * @param image 图片字节数组
     * @return 颜色描述（如：红色、蓝色、黑色等）
     */
    public String extractColor(byte[] image) {
        try {
            String objectResult = recognizeImage(image);
            String textResult = recognizeText(image);
            
            String combinedText = objectResult + " " + textResult;
            
            String[] colorKeywords = {
                "红色", "蓝色", "黑色", "白色", "绿色", "黄色", "紫色", "粉色",
                "橙色", "灰色", "银色", "金色", "棕色", "咖啡色", "深蓝色", "浅蓝色",
                "深红", "浅红", "墨绿", "翠绿", "米白", "乳白", "象牙白"
            };
            
            for (String color : colorKeywords) {
                if (combinedText.contains(color)) {
                    logger.info("检测到颜色: {}", color);
                    return color;
                }
            }
            
            return "";
        } catch (Exception e) {
            logger.error("颜色提取失败: {}", e.getMessage(), e);
            return "";
        }
    }

    /**
     * 综合识别图片内容（物体+文字）
     * 
     * @param image 图片字节数组
     * @return 综合识别结果
     */
    public String recognizeImageContent(byte[] image) {
        try {
            String objectResult = recognizeImage(image);
            String textResult = recognizeText(image);

            Map<String, Integer> resultMap = new HashMap<>();

            if (!objectResult.startsWith("未识别") && !objectResult.startsWith("识别失败")) {
                String[] objects = objectResult.split(", ");
                for (String obj : objects) {
                    if (obj.contains("(")) {
                        String name = obj.substring(0, obj.indexOf("(")).trim();
                        String scoreStr = obj.substring(obj.indexOf("(") + 1, obj.indexOf(")"));
                        int score = Integer.parseInt(scoreStr.replace("%", ""));
                        resultMap.put(name, score);
                    }
                }
            }

            StringBuilder finalResult = new StringBuilder();

            if (!resultMap.isEmpty()) {
                finalResult.append("识别到物品: ");
                resultMap.entrySet().stream()
                        .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                        .limit(5)
                        .forEach(entry -> finalResult.append(entry.getKey()).append("、"));
                if (finalResult.length() > 0) {
                    finalResult.deleteCharAt(finalResult.length() - 1);
                }
                finalResult.append("。");
            }

            if (!textResult.startsWith("未识别") && !textResult.startsWith("识别失败") && !textResult.isEmpty()) {
                if (finalResult.length() > 0) {
                    finalResult.append(" ");
                }
                finalResult.append("识别到文字: ").append(textResult);
            }

            if (finalResult.length() == 0) {
                finalResult.append("未识别到有效内容");
            }

            String result = finalResult.toString();
            logger.info("综合识别结果: {}", result);
            return result;

        } catch (Exception e) {
            logger.error("综合识别失败: {}", e.getMessage(), e);
            return "识别失败: " + e.getMessage();
        }
    }
}
