package com.campus.lostandfound.dto;

import lombok.Data;

import java.util.List;

@Data
public class RecognitionAnalyzeResponse {
    private ObjectResult objectResult;
    private OcrResult ocrResult;
    private Suggestions suggestions;
    private ImageFeature imageFeature;

    @Data
    public static class ObjectResult {
        private List<RecognitionItem> items;
    }

    @Data
    public static class OcrResult {
        private List<String> words;
    }

    @Data
    public static class Suggestions {
        private String category;
        private String description;
    }

    @Data
    public static class RecognitionItem {
        private String keyword;
        private Double score;
        private String category;
    }

    @Data
    public static class ImageFeature {
        private String color;
        private String shape;
        private Integer width;
        private Integer height;
        private Double aspectRatio;
    }
}
