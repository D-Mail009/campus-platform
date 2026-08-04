package com.campus.lostandfound.enums;

public enum ErrorCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "数据冲突"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    USER_DISABLED(1003, "账户已被禁用"),
    PASSWORD_ERROR(1004, "密码错误"),
    TOKEN_EXPIRED(1005, "令牌已过期"),
    TOKEN_INVALID(1006, "令牌无效"),

    POST_NOT_FOUND(2001, "帖子不存在"),
    POST_NOT_PUBLISHED(2002, "帖子未发布"),
    POST_CANNOT_EDIT(2003, "帖子无法编辑"),
    POST_CANNOT_DELETE(2004, "帖子无法删除"),

    ACTIVITY_NOT_FOUND(3001, "活动不存在"),
    ACTIVITY_FULL(3002, "活动人数已满"),
    ACTIVITY_REGISTRATION_CLOSED(3003, "报名已截止"),
    ACTIVITY_ALREADY_REGISTERED(3004, "已报名该活动"),
    ACTIVITY_CHECKIN_ALREADY(3005, "已完成签到"),
    ACTIVITY_CHECKIN_INVALID(3006, "签到码无效"),

    ITEM_NOT_FOUND(4001, "物品不存在"),
    ITEM_IMAGE_UPLOAD_FAILED(4002, "图片上传失败"),
    ITEM_RECOGNITION_FAILED(4003, "图片识别失败"),

    TRANSACTION_NOT_FOUND(5001, "交易不存在"),
    TRANSACTION_CANNOT_CANCEL(5002, "交易无法取消"),
    TRANSACTION_CANNOT_CONFIRM(5003, "交易无法确认"),
    TRANSACTION_SELLER_SELF(5004, "不能购买自己的商品"),

    FORUM_SECTION_NOT_FOUND(6001, "版块不存在"),
    FORUM_POST_NOT_FOUND(6002, "帖子不存在"),
    FORUM_REPLY_NOT_FOUND(6003, "回复不存在"),
    FORUM_MODERATOR_ALREADY(6004, "该用户已是版主"),
    FORUM_NO_PERMISSION(6005, "无权限操作"),

    FILE_TYPE_NOT_ALLOWED(7001, "文件类型不允许"),
    FILE_SIZE_EXCEEDED(7002, "文件大小超出限制"),
    FILE_UPLOAD_FAILED(7003, "文件上传失败"),

    BUSINESS_ERROR(8001, "业务处理异常"),
    DATA_CONFLICT(8002, "数据冲突"),
    VALIDATION_ERROR(8003, "数据校验失败");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
