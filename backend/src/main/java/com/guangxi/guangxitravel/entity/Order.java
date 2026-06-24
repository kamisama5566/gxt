package com.guangxi.guangxitravel.entity;



import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Order {
    private Long id;
    private String orderNo;
    private Long userId;
    private Long spotId;
    private Integer ticketCount;
    private BigDecimal totalPrice;
    private Integer status; // 0: 待支付, 1: 已支付, 2: 已取消, 3: 已完成
    private LocalDateTime createTime;
    private LocalDateTime payTime;
}
