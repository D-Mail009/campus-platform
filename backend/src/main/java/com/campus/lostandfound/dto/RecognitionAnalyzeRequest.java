package com.campus.lostandfound.dto;

import lombok.Data;

import java.util.List;

@Data
public class RecognitionAnalyzeRequest {
    private String imageBase64;
    private List<String> types;
}
