package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {
    
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);
    
    @Select("SELECT * FROM user WHERE email = #{email}")
    User findByEmail(String email);
    
    @Select("SELECT * FROM user WHERE phone = #{phone}")
    User findByPhone(String phone);
    
    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Long id);
    
    @Insert("INSERT INTO user(username, password, nickname, email, phone, role, status, create_time, update_time, balance, total_recharge, total_tip) " +
            "VALUES(#{username}, #{password}, #{nickname}, #{email}, #{phone}, #{role}, #{status}, #{createTime}, #{updateTime}, #{balance}, #{totalRecharge}, #{totalTip})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
    
    @Update("UPDATE user SET nickname=#{nickname}, email=#{email}, phone=#{phone}, avatar=#{avatar}, status=#{status}, role=#{role}, update_time=#{updateTime} WHERE id=#{id}")
    int update(User user);
    
    @Update("UPDATE user SET role=#{role}, update_time=NOW() WHERE id=#{id}")
    int updateRole(@Param("id") Long id, @Param("role") String role);

    @Update("UPDATE user SET status=#{status}, update_time=NOW() WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") int status);
    
    @Delete("DELETE FROM user WHERE id = #{id}")
    int deleteById(Long id);
    
    @Select("SELECT COUNT(*) FROM user")
    int countAll();
    
    @Select("SELECT * FROM user")
    List<User> findAll();
}
