package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.entity.NotificationVO;
import com.guangxi.guangxitravel.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public ResponseEntity<?> getNotifications(@RequestParam(required = false) Long userId) {
        try {
            List<NotificationVO> notifications = notificationService.getNotifications(userId);
            int unreadCount = notificationService.getUnreadCount(userId);
            return ResponseEntity.ok(Map.of(
                "notifications", notifications,
                "unreadCount", unreadCount
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
