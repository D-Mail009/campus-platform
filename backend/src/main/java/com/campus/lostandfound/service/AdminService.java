package com.campus.lostandfound.service;

import com.campus.lostandfound.entity.Comment;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.User;

import java.util.List;
import java.util.Map;

/**
 * 管理员服务接口。
 */
public interface AdminService {

    /**
     * 获取所有待审核的物品信息，按提交时间排列。
     */
    List<ItemPost> getPendingPosts();

    /**
     * 审核通过：将状态更新为 PUBLISHED。
     */
    ItemPost approvePost(Long postId);

    /**
     * 审核拒绝：将状态更新为 REJECTED，并向发布者发送通知说明原因。
     */
    ItemPost rejectPost(Long postId, String reason);

    /**
     * 删除物品信息，并向发布者发送通知。
     */
    void deletePost(Long postId);

    /**
     * 获取所有用户列表。
     */
    List<User> getUserList();

    /**
     * 搜索用户（按学号或姓名搜索）。
     */
    List<User> searchUsers(String keyword);

    /**
     * 禁用用户账户。
     */
    User disableUser(Long userId);

    /**
     * 启用用户账户。
     */
    User enableUser(Long userId);

    /**
     * 管理员手动调整用户信用积分。
     */
    void adjustCredit(Long userId, int delta, String reason);

    /**
     * 重置用户密码为临时密码，并通知用户。
     *
     * @return 生成的临时密码（明文，用于通知用户）
     */
    String resetPassword(Long userId);

    /**
     * 发布系统公告，向所有用户发送通知。
     */
    void publishAnnouncement(String title, String content);

    // ========== 新增功能 ==========

    /**
     * 获取统计数据仪表盘信息。
     */
    Map<String, Object> getDashboardStats();

    /**
     * 获取所有信息列表（支持筛选）。
     */
    List<ItemPost> getAllPosts(String type, String status, String category, String keyword);

    /**
     * 管理员修改信息状态。
     */
    ItemPost updatePostStatus(Long postId, String status);

    /**
     * 获取所有评论列表。
     */
    List<Map<String, Object>> getAllComments(String keyword);

    /**
     * 管理员删除评论。
     */
    void deleteComment(Long commentId);

    /**
     * 失物招领智能匹配。
     */
    List<Map<String, Object>> getMatchingPosts();

    /**
     * 获取所有物品类别及统计。
     */
    List<Map<String, Object>> getCategoryStats();

    /**
     * 获取趋势统计数据（近N天）。
     */
    Map<String, Object> getTrendStats(int days);
}
