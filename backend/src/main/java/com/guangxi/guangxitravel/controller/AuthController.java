package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.dto.LoginRequest;
import com.guangxi.guangxitravel.dto.LoginResponse;
import com.guangxi.guangxitravel.dto.RegisterRequest;
import com.guangxi.guangxitravel.entity.User;
import com.guangxi.guangxitravel.service.AuthService;
import com.guangxi.guangxitravel.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        System.out.println("=== 收到登录请求 ===");
        System.out.println("用户名: " + request.getUsername());
        System.out.println("密码长度: " + (request.getPassword() != null ? request.getPassword().length() : 0));
        
        try {
            LoginResponse response = authService.login(request);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "登录成功");
            result.put("data", response);
            System.out.println("登录成功，返回token: " + response.getToken().substring(0, 20) + "...");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.err.println("登录失败: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        System.out.println("=== 收到注册请求 ===");
        System.out.println("用户名: " + request.getUsername());
        System.out.println("昵称: " + request.getNickname());
        
        try {
            User user = authService.register(request);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "注册成功");
            result.put("data", Map.of(
                "userId", user.getId(),
                "username", user.getUsername(),
                "nickname", user.getNickname()
            ));
            System.out.println("注册成功，用户ID: " + user.getId());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.err.println("注册失败: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/info")
    public ResponseEntity<?> getUserInfo(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            if (token == null || !token.startsWith("Bearer ")) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "未提供有效的认证信息"
                ));
            }
            
            String username = jwtUtil.getUsernameFromToken(token.replace("Bearer ", ""));
            User user = authService.getCurrentUser(username);
            
            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "用户不存在"
                ));
            }
            
            user.setPassword(null);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", user);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "获取用户信息失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/update")
    public ResponseEntity<?> updateUserInfo(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody User userInfo) {
        try {
            if (token == null || !token.startsWith("Bearer ")) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "未提供有效的认证信息"
                ));
            }
            
            String username = jwtUtil.getUsernameFromToken(token.replace("Bearer ", ""));
            User user = authService.getCurrentUser(username);
            
            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "用户不存在"
                ));
            }
            
            boolean success = authService.updateUserInfo(user.getId(), userInfo);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", success);
            result.put("message", success ? "更新成功" : "更新失败");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody Map<String, String> passwordData) {
        try {
            if (token == null || !token.startsWith("Bearer ")) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "未提供有效的认证信息"
                ));
            }
            
            String username = jwtUtil.getUsernameFromToken(token.replace("Bearer ", ""));
            User user = authService.getCurrentUser(username);
            
            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "用户不存在"
                ));
            }
            
            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");
            
            boolean success = authService.changePassword(user.getId(), oldPassword, newPassword);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", success);
            result.put("message", success ? "密码修改成功" : "密码修改失败");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
