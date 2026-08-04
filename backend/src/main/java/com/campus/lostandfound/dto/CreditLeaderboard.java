package com.campus.lostandfound.dto;

import lombok.Data;

/**
 * 信用积分排行榜项 DTO
 */
@Data
public class CreditLeaderboard {

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String name;

    /** 头像 */
    private String avatar;

    /** 本周/本月/总积分 */
    private Integer credit;

    /** 积分变动 */
    private Integer change;

    /** 等级 */
    private Integer level;

    /** 等级名称 */
    private String levelName;

    /** 排名 */
    private Integer rank;

    public CreditLeaderboard() {
    }

    public CreditLeaderboard(Long userId, String name, String avatar, Integer credit, Integer change, Integer level) {
        this.userId = userId;
        this.name = name;
        this.avatar = avatar;
        this.credit = credit;
        this.change = change;
        this.level = level;
    }
}
