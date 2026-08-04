package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.dto.GeoCodeResult;
import com.campus.lostandfound.service.AmapService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 高德地图服务实现类
 */
@Slf4j
@Service
public class AmapServiceImpl implements AmapService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.amap.api-key}")
    private String apiKey;

    @Value("${app.amap.geo-code-url:https://restapi.amap.com/v3/geocode/geo}")
    private String geoCodeUrl;

    @Value("${app.amap.reverse-geo-code-url:https://restapi.amap.com/v3/geocode/regeo}")
    private String reverseGeoCodeUrl;

    public AmapServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public GeoCodeResult geoCode(String address) {
        if (address == null || address.trim().isEmpty()) {
            return GeoCodeResult.failure("地址不能为空");
        }

        try {
            Map<String, String> params = new HashMap<>();
            params.put("address", address);
            params.put("key", apiKey);
            params.put("city", "周口");

            String response = restTemplate.getForObject(geoCodeUrl, String.class, params);
            JsonNode root = objectMapper.readTree(response);

            String status = root.get("status").asText();
            if (!"1".equals(status)) {
                String errorMsg = root.has("info") ? root.get("info").asText() : "地理编码失败";
                log.warn("地理编码失败, 地址: {}, 错误: {}", address, errorMsg);
                return GeoCodeResult.failure(errorMsg);
            }

            JsonNode geocodes = root.get("geocodes");
            if (geocodes == null || geocodes.size() == 0) {
                return GeoCodeResult.failure("未找到匹配的地址");
            }

            JsonNode first = geocodes.get(0);
            String location = first.get("location").asText();
            String[] coords = location.split(",");

            GeoCodeResult result = new GeoCodeResult();
            result.setSuccess(true);
            result.setLongitude(Double.parseDouble(coords[0]));
            result.setLatitude(Double.parseDouble(coords[1]));
            result.setFormattedAddress(first.get("formatted_address").asText());

            if (first.has("province")) {
                result.setProvince(first.get("province").asText());
            }
            if (first.has("city")) {
                result.setCity(first.get("city").asText());
            }
            if (first.has("district")) {
                result.setDistrict(first.get("district").asText());
            }
            if (first.has("township")) {
                result.setTownship(first.get("township").asText());
            }
            if (first.has("street")) {
                result.setStreet(first.get("street").asText());
            }
            if (first.has("number")) {
                result.setStreetNumber(first.get("number").asText());
            }

            log.debug("地理编码成功, 地址: {}, 坐标: {}", address, location);
            return result;

        } catch (Exception e) {
            log.error("地理编码异常, 地址: {}", address, e);
            return GeoCodeResult.failure("地理编码服务异常");
        }
    }

    @Override
    public String reverseGeoCode(double latitude, double longitude) {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("location", longitude + "," + latitude);
            params.put("key", apiKey);
            params.put("radius", "100");
            params.put("extensions", "base");

            String response = restTemplate.getForObject(reverseGeoCodeUrl, String.class, params);
            JsonNode root = objectMapper.readTree(response);

            String status = root.get("status").asText();
            if (!"1".equals(status)) {
                String errorMsg = root.has("info") ? root.get("info").asText() : "逆地理编码失败";
                log.warn("逆地理编码失败, 坐标: {}, 错误: {}", longitude + "," + latitude, errorMsg);
                return null;
            }

            JsonNode regeocode = root.get("regeocode");
            if (regeocode == null) {
                return null;
            }

            return regeocode.get("formatted_address").asText();

        } catch (Exception e) {
            log.error("逆地理编码异常, 坐标: {},{}", latitude, longitude, e);
            return null;
        }
    }
}