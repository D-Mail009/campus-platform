package com.campus.lostandfound.util;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

public class TestUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert object to JSON", e);
        }
    }

    public static Map<String, String> createLoginPayload(String studentId, String password) {
        Map<String, String> payload = new HashMap<>();
        payload.put("studentId", studentId);
        payload.put("password", password);
        return payload;
    }

    public static Map<String, Object> createRegisterPayload(String studentId, String password, String nickname, String phone) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("studentId", studentId);
        payload.put("password", password);
        payload.put("nickname", nickname);
        payload.put("phone", phone);
        return payload;
    }

    public static Map<String, Object> createPostPayload(String type, String itemName, String category, 
                                                        String location, String description) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", type);
        payload.put("itemName", itemName);
        payload.put("category", category);
        payload.put("location", location);
        payload.put("description", description);
        return payload;
    }
}