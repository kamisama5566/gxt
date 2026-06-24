package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UserWallet {
    private Integer id;
    private Integer userId;
    private BigDecimal balance;
    private BigDecimal totalRecharge;
    private BigDecimal totalTip;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
