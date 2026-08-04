package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物品转交记录实体类
 */
@Data
@TableName("item_transfer")
public class ItemTransfer {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 物品ID */
    private Long itemPostId;

    /** 转交人ID */
    private Long fromUserId;

    /** 接收人ID */
    private Long toUserId;

    /** 转交类型：HAND_IN-上交/MANAGE-代管/RETURN-归还 */
    private String transferType;

    /** 转交地点 */
    private String location;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
