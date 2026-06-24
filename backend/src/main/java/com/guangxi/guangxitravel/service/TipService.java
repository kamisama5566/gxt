package com.guangxi.guangxitravel.service;

import com.guangxi.guangxitravel.entity.*;
import com.guangxi.guangxitravel.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class TipService {
    
    @Autowired
    private VirtualItemMapper virtualItemMapper;
    
    @Autowired
    private UserWalletMapper userWalletMapper;
    
    @Autowired
    private TipRecordMapper tipRecordMapper;
    
    // 获取所有可打赏商品
    public List<VirtualItem> getAvailableItems() {
        return virtualItemMapper.findAllAvailable();
    }
    
    // 获取用户钱包信息
    public Map<String, Object> getUserWallet(Integer userId) {
        UserWallet wallet = userWalletMapper.findByUserId(userId);
        if (wallet == null) {
            // 初始化钱包
            wallet = new UserWallet();
            wallet.setUserId(userId);
            wallet.setBalance(BigDecimal.ZERO);
            wallet.setTotalRecharge(BigDecimal.ZERO);
            wallet.setTotalTip(BigDecimal.ZERO);
            userWalletMapper.insert(wallet);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("balance", wallet.getBalance());
        result.put("totalRecharge", wallet.getTotalRecharge());
        result.put("totalTip", wallet.getTotalTip());
        return result;
    }
    
    // 充值
    @Transactional
    public Map<String, Object> recharge(Integer userId, BigDecimal amount) {
        Map<String, Object> result = new HashMap<>();
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            result.put("success", false);
            result.put("message", "充值金额必须大于0");
            return result;
        }
        
        userWalletMapper.addBalance(userId, amount);
        
        UserWallet wallet = userWalletMapper.findByUserId(userId);
        result.put("success", true);
        result.put("balance", wallet.getBalance());
        result.put("message", "充值成功");
        return result;
    }
    
    // 打赏
    @Transactional
    public Map<String, Object> tip(Integer userId, Integer itemId, String message) {
        Map<String, Object> result = new HashMap<>();
        
        // 查询商品
        List<VirtualItem> items = virtualItemMapper.findAll();
        VirtualItem item = items.stream()
            .filter(i -> i.getId().equals(itemId))
            .findFirst()
            .orElse(null);
        
        if (item == null) {
            result.put("success", false);
            result.put("message", "商品不存在");
            return result;
        }
        
        // 检查余额
        UserWallet wallet = userWalletMapper.findByUserId(userId);
        if (wallet == null || wallet.getBalance().compareTo(item.getPrice()) < 0) {
            result.put("success", false);
            result.put("message", "余额不足，请先充值");
            return result;
        }
        
        // 扣除余额
        userWalletMapper.deductBalance(userId, item.getPrice());
        
        // 记录打赏
        TipRecord record = new TipRecord();
        record.setUserId(userId);
        record.setItemId(itemId);
        record.setItemName(item.getName());
        record.setPrice(item.getPrice());
        record.setMessage(message);
        tipRecordMapper.insert(record);
        
        result.put("success", true);
        result.put("message", "打赏成功！感谢您的支持 🎉");
        return result;
    }
    
    // 获取用户打赏记录
    public List<TipRecord> getUserTipRecords(Integer userId) {
        return tipRecordMapper.findByUserId(userId);
    }
    
    // 获取最近打赏记录（管理端用）
    public List<TipRecord> getRecentTips() {
        return tipRecordMapper.findRecent();
    }
}
