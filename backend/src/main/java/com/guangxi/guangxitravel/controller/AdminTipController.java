package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.entity.VirtualItem;
import com.guangxi.guangxitravel.mapper.VirtualItemMapper;
import com.guangxi.guangxitravel.service.TipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/tip")
@CrossOrigin(origins = "*")
public class AdminTipController {
    
    @Autowired
    private VirtualItemMapper virtualItemMapper;
    
    @Autowired
    private TipService tipService;
    
    // 获取所有商品
    @GetMapping("/items")
    public ResponseEntity<?> getItems() {
        return ResponseEntity.ok(virtualItemMapper.findAll());
    }
    
    // 添加商品
    @PostMapping("/item")
    public ResponseEntity<?> addItem(@RequestBody VirtualItem item) {
        virtualItemMapper.insert(item);
        return ResponseEntity.ok(Map.of("success", true, "message", "添加成功"));
    }
    
    // 更新商品
    @PutMapping("/item/{id}")
    public ResponseEntity<?> updateItem(@PathVariable Integer id, @RequestBody VirtualItem item) {
        item.setId(id);
        virtualItemMapper.update(item);
        return ResponseEntity.ok(Map.of("success", true, "message", "更新成功"));
    }
    
    // 删除商品
    @DeleteMapping("/item/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable Integer id) {
        virtualItemMapper.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "删除成功"));
    }
    
    // 获取打赏统计
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok(tipService.getRecentTips());
    }
}
