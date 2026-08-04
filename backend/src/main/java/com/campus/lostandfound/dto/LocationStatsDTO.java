package com.campus.lostandfound.dto;

import lombok.Data;

/**
 * 地点统计DTO - 用于高发地点统计展示
 */
@Data
public class LocationStatsDTO {

    /** 地点名称 */
    private String location;

    /** 纬度 */
    private Double latitude;

    /** 经度 */
    private Double longitude;

    /** 总数 */
    private Long count;

    /** 失物数量 */
    private Long lostCount;

    /** 拾物数量 */
    private Long foundCount;
}