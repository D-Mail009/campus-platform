package com.campus.lostandfound.dto;

import lombok.Data;

/**
 * 地理编码结果
 */
@Data
public class GeoCodeResult {

    /** 是否成功 */
    private boolean success;

    /** 纬度 */
    private Double latitude;

    /** 经度 */
    private Double longitude;

    /** 格式化地址 */
    private String formattedAddress;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 区县 */
    private String district;

    /** 乡镇 */
    private String township;

    /** 街道 */
    private String street;

    /** 门牌号 */
    private String streetNumber;

    /** 错误信息 */
    private String errorMessage;

    public static GeoCodeResult failure(String errorMessage) {
        GeoCodeResult result = new GeoCodeResult();
        result.setSuccess(false);
        result.setErrorMessage(errorMessage);
        return result;
    }

    public static GeoCodeResult success(double latitude, double longitude, String formattedAddress) {
        GeoCodeResult result = new GeoCodeResult();
        result.setSuccess(true);
        result.setLatitude(latitude);
        result.setLongitude(longitude);
        result.setFormattedAddress(formattedAddress);
        return result;
    }
}