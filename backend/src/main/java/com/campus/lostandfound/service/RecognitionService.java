package com.campus.lostandfound.service;

import com.campus.lostandfound.dto.MatchResponse;
import com.campus.lostandfound.dto.RecognitionAnalyzeResponse;
import com.campus.lostandfound.entity.ItemPost;

import java.util.List;

public interface RecognitionService {

    RecognitionAnalyzeResponse analyzeImage(String imageBase64, String[] types);

    MatchResponse findMatches(Long postId, Integer limit);

    List<String> generateTags(String imageUrl);

    List<ItemPost> findMatchedItems(String imageUrl, String type);

    void matchFoundItem(ItemPost foundItem);
}
