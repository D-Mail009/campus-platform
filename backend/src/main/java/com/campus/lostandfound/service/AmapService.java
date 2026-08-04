package com.campus.lostandfound.service;

import com.campus.lostandfound.dto.GeoCodeResult;

/**
 * 高德地图服务接口
 */
public interface AmapService {

    /**
     * 地理编码 - 将地址转换为经纬度
     *
     * @param address 地址字符串
     * @return 地理编码结果
     */
    GeoCodeResult geoCode(String address);

    /**
     * 逆地理编码 - 将经纬度转换为地址
     *
     * @param latitude  纬度
     * @param longitude 经度
     * @return 地址信息
     */
    String reverseGeoCode(double latitude, double longitude);
}