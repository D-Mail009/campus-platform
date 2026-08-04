package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.entity.SignInRecord;
import com.campus.lostandfound.exception.BadRequestException;
import com.campus.lostandfound.mapper.SignInRecordMapper;
import com.campus.lostandfound.service.BadgeService;
import com.campus.lostandfound.service.CreditService;
import com.campus.lostandfound.service.SignInService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Service
public class SignInServiceImpl implements SignInService {

    private static final Logger logger = LoggerFactory.getLogger(SignInServiceImpl.class);

    @Autowired
    private SignInRecordMapper signInMapper;

    @Autowired
    private CreditService creditService;

    @Autowired
    private BadgeService badgeService;

    @Override
    public Map<String, Object> signIn(Long userId) {
        LocalDate today = LocalDate.now();

        SignInRecord existing = signInMapper.findByUserIdAndDate(userId, today);
        if (existing != null) {
            throw new BadRequestException("今日已签到");
        }

        int consecutiveDays = calculateConsecutiveDays(userId);
        int bonusPoints = calculateBonusPoints(consecutiveDays);

        SignInRecord record = new SignInRecord();
        record.setUserId(userId);
        record.setSignDate(today);
        record.setBonusPoints(bonusPoints);
        record.setConsecutiveDays(consecutiveDays + 1);
        record.setCreatedAt(LocalDateTime.now());
        signInMapper.insert(record);

        creditService.addCredit(userId, bonusPoints, "每日签到");

        badgeService.checkAndAwardBadges(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("bonusPoints", bonusPoints);
        result.put("consecutiveDays", consecutiveDays + 1);
        result.put("totalPoints", bonusPoints);
        result.put("signDate", today);

        logger.info("用户 {} 签到成功，连续 {} 天，获得 {} 积分",
                userId, consecutiveDays + 1, bonusPoints);

        return result;
    }

    @Override
    public Map<String, Object> getSignInInfo(Long userId) {
        LocalDate today = LocalDate.now();
        SignInRecord todayRecord = signInMapper.findByUserIdAndDate(userId, today);
        SignInRecord latestRecord = signInMapper.findLatestByUserId(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("signedToday", todayRecord != null);
        result.put("consecutiveDays", latestRecord != null ? latestRecord.getConsecutiveDays() : 0);

        if (todayRecord != null) {
            result.put("todayBonus", todayRecord.getBonusPoints());
        } else {
            int consecutiveDays = calculateConsecutiveDays(userId);
            result.put("todayBonus", calculateBonusPoints(consecutiveDays));
        }

        Integer totalPoints = signInMapper.sumBonusPoints(userId);
        result.put("totalPoints", totalPoints != null ? totalPoints : 0);

        return result;
    }

    private int calculateConsecutiveDays(Long userId) {
        int days = 0;
        LocalDate date = LocalDate.now().minusDays(1);

        while (true) {
            SignInRecord record = signInMapper.findByUserIdAndDate(userId, date);
            if (record == null) {
                break;
            }
            days++;
            date = date.minusDays(1);
        }

        return days;
    }

    private int calculateBonusPoints(int consecutiveDays) {
        if (consecutiveDays >= 30) {
            return 20;
        } else if (consecutiveDays >= 7) {
            return 10;
        } else if (consecutiveDays >= 3) {
            return 5;
        } else {
            return 2;
        }
    }
}
