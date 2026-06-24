package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.service.TipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/tip")
@CrossOrigin(origins = "*")
public class TipController {
    
    @Autowired
    private TipService tipService;
    
    // 获取可打赏商品列表
    @GetMapping("/items")
    public ResponseEntity<?> getItems() {
        return ResponseEntity.ok(tipService.getAvailableItems());
    }
    
    // 获取用户钱包信息
    @GetMapping("/wallet")
    public ResponseEntity<?> getWallet(@RequestParam Integer userId) {
        return ResponseEntity.ok(tipService.getUserWallet(userId));
    }
    
    // 充值
    @PostMapping("/recharge")
    public ResponseEntity<?> recharge(@RequestBody Map<String, Object> params) {
        Integer userId = (Integer) params.get("userId");
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        return ResponseEntity.ok(tipService.recharge(userId, amount));
    }
    
    // 打赏
    @PostMapping("/send")
    public ResponseEntity<?> sendTip(@RequestBody Map<String, Object> params) {
        Integer userId = (Integer) params.get("userId");
        Integer itemId = (Integer) params.get("itemId");
        String message = (String) params.get("message");
        return ResponseEntity.ok(tipService.tip(userId, itemId, message));
    }
    
    // 获取用户打赏记录
    @GetMapping("/records")
    public ResponseEntity<?> getRecords(@RequestParam Integer userId) {
        return ResponseEntity.ok(tipService.getUserTipRecords(userId));
    }
}
