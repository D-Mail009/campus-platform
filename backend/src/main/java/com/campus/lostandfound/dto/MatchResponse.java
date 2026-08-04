package com.campus.lostandfound.dto;

import lombok.Data;

import java.util.List;

@Data
public class MatchResponse {
    private List<MatchItem> matches;

    @Data
    public static class MatchItem {
        private Long postId;
        private String type;
        private String itemName;
        private Integer matchScore;
        private List<String> matchReasons;
    }
}
