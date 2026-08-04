package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 发布物品信息请求 DTO。
 */
@Data
public class CreatePostRequest {

    /** 信息类型: LOST / FOUND */
    @NotBlank(message = "信息类型不能为空")
    private String type;

    /** 物品类别 */
    @NotBlank(message = "物品类别不能为空")
    private String category;

    /** 物品名称 */
    @NotBlank(message = "物品名称不能为空")
    private String itemName;

    /** 文字描述 */
    @NotBlank(message = "文字描述不能为空")
    private String description;

    /** 地点 */
    @NotBlank(message = "地点不能为空")
    private String location;

    /**
     * 地图选点纬度（可选）。发布端在地图上点击选点时传入，服务端优先采用，避免仅按文字地址地理编码产生偏移。
     */
    private Double latitude;

    /**
     * 地图选点经度（可选），需与 latitude 同时有效。
     */
    private Double longitude;

    /** 丢失/拾获时间 */
    @NotNull(message = "时间不能为空")
    private LocalDateTime eventTime;

    /** 悬赏金额（可选） */
    private BigDecimal reward;

    /** 图片 URL 列表（可选） */
    private List<String> images;
}
