package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.SignInRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 签到记录 Mapper 接口
 */
@Mapper
public interface SignInRecordMapper extends BaseMapper<SignInRecord> {

    @Select("SELECT * FROM sign_in_record WHERE user_id = #{userId} AND sign_date = #{signDate} LIMIT 1")
    SignInRecord findByUserIdAndDate(@Param("userId") Long userId, @Param("signDate") LocalDate signDate);

    @Select("SELECT * FROM sign_in_record WHERE user_id = #{userId} ORDER BY sign_date DESC LIMIT 1")
    SignInRecord findLatestByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM sign_in_record WHERE user_id = #{userId} AND sign_date >= #{startDate}")
    int countSignInsSince(@Param("userId") Long userId, @Param("startDate") LocalDate startDate);

    @Select("SELECT SUM(bonus_points) FROM sign_in_record WHERE user_id = #{userId}")
    Integer sumBonusPoints(@Param("userId") Long userId);

    @Select("SELECT * FROM sign_in_record WHERE user_id = #{userId} AND sign_date BETWEEN #{startDate} AND #{endDate}")
    List<SignInRecord> selectByUserIdAndDateRange(@Param("userId") Long userId,
                                                    @Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate);
}
