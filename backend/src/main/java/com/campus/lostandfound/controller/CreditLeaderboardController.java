package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.CreditLeaderboard;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.mapper.CreditLogMapper;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.CreditService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/credit-leaderboard")
public class CreditLeaderboardController {

    private final CreditLogMapper creditLogMapper;
    private final UserMapper userMapper;
    private final CreditService creditService;

    public CreditLeaderboardController(CreditLogMapper creditLogMapper,
                                     UserMapper userMapper,
                                     CreditService creditService) {
        this.creditLogMapper = creditLogMapper;
        this.userMapper = userMapper;
        this.creditService = creditService;
    }

    @GetMapping("/weekly")
    public Result<Map<String, Object>> getWeeklyLeaderboard() {
        LocalDateTime weekStart = LocalDateTime.now()
                .with(java.time.DayOfWeek.MONDAY)
                .with(LocalTime.MIN);

        List<CreditLeaderboard> list = creditLogMapper.getTopUsersThisWeek(weekStart);

        List<CreditLeaderboard> rankedList = assignRanks(list);

        Map<String, Object> result = Map.of(
                "list", rankedList,
                "updateTime", LocalDateTime.now()
        );
        return Result.success(result);
    }

    @GetMapping("/monthly")
    public Result<Map<String, Object>> getMonthlyLeaderboard() {
        LocalDateTime monthStart = LocalDateTime.now()
                .withDayOfMonth(1)
                .with(LocalTime.MIN);

        List<CreditLeaderboard> list = creditLogMapper.getTopUsersThisMonth(monthStart);

        List<CreditLeaderboard> rankedList = assignRanks(list);

        Map<String, Object> result = Map.of(
                "list", rankedList,
                "updateTime", LocalDateTime.now()
        );
        return Result.success(result);
    }

    @GetMapping("/all-time")
    public Result<Map<String, Object>> getAllTimeLeaderboard() {
        List<CreditLeaderboard> list = userMapper.getTopUsersByCredit();

        List<CreditLeaderboard> rankedList = assignRanks(list);

        for (CreditLeaderboard item : rankedList) {
            item.setLevelName(creditService.getLevelName(item.getLevel()));
        }

        Map<String, Object> result = Map.of(
                "list", rankedList,
                "updateTime", LocalDateTime.now()
        );
        return Result.success(result);
    }

    private List<CreditLeaderboard> assignRanks(List<CreditLeaderboard> list) {
        int rank = 1;
        for (CreditLeaderboard item : list) {
            item.setRank(rank++);
            if (item.getLevel() != null) {
                item.setLevelName(creditService.getLevelName(item.getLevel()));
            }
        }
        return list;
    }
}
