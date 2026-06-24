package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.UserWallet;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserWalletMapper {
    @Select("SELECT * FROM user_wallet WHERE user_id = #{userId}")
    UserWallet findByUserId(Integer userId);
    
    @Insert("INSERT INTO user_wallet (user_id, balance, total_recharge, total_tip, create_time, update_time) " +
            "VALUES (#{userId}, #{balance}, #{totalRecharge}, #{totalTip}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserWallet wallet);
    
    @Update("UPDATE user_wallet SET balance = balance + #{amount} WHERE user_id = #{userId}")
    int addBalance(@Param("userId") Integer userId, @Param("amount") java.math.BigDecimal amount);
    
    @Update("UPDATE user_wallet SET balance = balance - #{amount}, total_tip = total_tip + #{amount} WHERE user_id = #{userId}")
    int deductBalance(@Param("userId") Integer userId, @Param("amount") java.math.BigDecimal amount);
}
