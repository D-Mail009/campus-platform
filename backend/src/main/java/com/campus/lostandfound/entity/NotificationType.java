package com.campus.lostandfound.entity;

/**
 * 通知类型枚举。
 * 对应 notification 表的 type 字段：COMMENT / REPLY / SYSTEM / CREDIT。
 */
public enum NotificationType {
    /** 评论通知 */
    COMMENT,
    /** 回复通知 */
    REPLY,
    /** 系统公告 */
    SYSTEM,
    /** 信用积分变动 */
    CREDIT,
    /** 二手商品联系通知 */
    SECOND_HAND_CONTACT,
    /** 失物联系请求 */
    CONTACT_REQUEST,
    /** 联系请求已通过 */
    CONTACT_ACCEPTED,
    /** 联系请求被拒绝 */
    CONTACT_REJECTED
}
