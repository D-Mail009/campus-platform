package com.campus.lostandfound.service;

/**
 * 信用积分服务接口
 */
public interface CreditService {

    /**
     * 增加积分
     */
    void addCredit(Long userId, Integer amount, String reason);

    /**
     * 扣除积分
     */
    void deductCredit(Long userId, Integer amount, String reason);

    /**
     * 调整积分
     */
    void adjustCredit(Long userId, int points, String reason);

    /**
     * 计算信用等级
     */
    static int calculateLevel(int creditScore) {
        if (creditScore <= 20) {
            return 1;
        } else if (creditScore <= 50) {
            return 2;
        } else if (creditScore <= 100) {
            return 3;
        } else if (creditScore <= 200) {
            return 4;
        } else {
            return 5;
        }
    }

    /**
     * 根据等级判断是否需要审核
     */
    boolean needsReview(Long userId);

    /**
     * 获取用户等级名称
     */
    String getLevelName(Integer level);

    /**
     * 初始化用户信用信息
     */
    void initializeCredit(Long userId);
}
