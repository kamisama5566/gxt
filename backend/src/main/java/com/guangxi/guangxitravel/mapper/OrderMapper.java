package com.guangxi.guangxitravel.mapper;



import com.guangxi.guangxitravel.entity.Order;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface OrderMapper {
    
    @Select("SELECT o.*, s.name as spotName FROM `order` o LEFT JOIN spot s ON o.spot_id = s.id " +
            "WHERE o.user_id = #{userId} ORDER BY o.create_time DESC")
    List<Order> findByUserId(Long userId);
    
    @Select("SELECT o.*, s.name as spotName, u.username FROM `order` o " +
            "LEFT JOIN spot s ON o.spot_id = s.id " +
            "LEFT JOIN user u ON o.user_id = u.id ORDER BY o.create_time DESC")
    List<Order> findAll();
    
    @Select("SELECT * FROM `order` WHERE id = #{id}")
    Order findById(Long id);
    
    @Insert("INSERT INTO `order`(order_no, user_id, spot_id, ticket_count, total_price, status, create_time) " +
            "VALUES(#{orderNo}, #{userId}, #{spotId}, #{ticketCount}, #{totalPrice}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);
    
    @Update("UPDATE `order` SET status = #{status}, pay_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Delete("DELETE FROM `order` WHERE id = #{id}")
    int deleteById(Long id);
}
