package com.guangxi.guangxitravel.service;

import com.guangxi.guangxitravel.dto.LoginRequest;
import com.guangxi.guangxitravel.dto.LoginResponse;
import com.guangxi.guangxitravel.dto.RegisterRequest;
import com.guangxi.guangxitravel.entity.User;
import com.guangxi.guangxitravel.entity.UserWallet;
import com.guangxi.guangxitravel.mapper.UserMapper;
import com.guangxi.guangxitravel.mapper.UserWalletMapper;
import com.guangxi.guangxitravel.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

@Service
public class AuthService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private UserWalletMapper userWalletMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{4,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    
    public LoginResponse login(LoginRequest request) {
        System.out.println("=== 登录请求 ===");
        System.out.println("用户名: " + request.getUsername());
        
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }
        
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }
        
        User user = userMapper.findByUsername(request.getUsername());
        
        if (user == null) {
            System.out.println("用户不存在: " + request.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }
        
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用，请联系管理员");
        }
        
        boolean matches = passwordEncoder.matches(request.getPassword(), user.getPassword());
        if (!matches) {
            System.out.println("密码错误: " + request.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }
        
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        
        System.out.println("登录成功: " + user.getUsername());
        return new LoginResponse(token, user.getUsername(), user.getNickname(), user.getRole(), user.getId(), user.getAvatar());
    }
    
    @Transactional
    public User register(RegisterRequest request) {
        System.out.println("=== 注册请求 ===");
        System.out.println("用户名: " + request.getUsername());
        
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }
        
        if (!USERNAME_PATTERN.matcher(request.getUsername()).matches()) {
            throw new RuntimeException("用户名格式错误：只能包含字母、数字和下划线，长度4-20位");
        }
        
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            throw new RuntimeException("密码长度至少6位");
        }
        
        User existingUser = userMapper.findByUsername(request.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (!EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
                throw new RuntimeException("邮箱格式不正确");
            }
            User existingEmail = userMapper.findByEmail(request.getEmail());
            if (existingEmail != null) {
                throw new RuntimeException("该邮箱已被注册");
            }
        }
        
        if (request.getPhone() != null && !request.getPhone().isEmpty()) {
            if (!PHONE_PATTERN.matcher(request.getPhone()).matches()) {
                throw new RuntimeException("手机号格式不正确");
            }
            User existingPhone = userMapper.findByPhone(request.getPhone());
            if (existingPhone != null) {
                throw new RuntimeException("该手机号已被注册");
            }
        }
        
        User newUser = new User();
        newUser.setUsername(request.getUsername());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setNickname(request.getNickname() != null && !request.getNickname().isEmpty() 
            ? request.getNickname() 
            : request.getUsername());
        newUser.setEmail(request.getEmail());
        newUser.setPhone(request.getPhone());
        newUser.setRole(request.getRole() != null && !request.getRole().isEmpty()
            ? request.getRole() : "user");
        newUser.setStatus(1);
        newUser.setCreateTime(LocalDateTime.now());
        newUser.setUpdateTime(LocalDateTime.now());
        newUser.setBalance(0);
        newUser.setTotalRecharge(0);
        newUser.setTotalTip(0);
        
        userMapper.insert(newUser);
        
        UserWallet wallet = new UserWallet();
        wallet.setUserId(newUser.getId().intValue());
        wallet.setBalance(java.math.BigDecimal.ZERO);
        wallet.setTotalRecharge(java.math.BigDecimal.ZERO);
        wallet.setTotalTip(java.math.BigDecimal.ZERO);
        wallet.setCreateTime(LocalDateTime.now());
        wallet.setUpdateTime(LocalDateTime.now());
        userWalletMapper.insert(wallet);
        
        System.out.println("注册成功，用户ID: " + newUser.getId());
        return newUser;
    }
    
    public User getCurrentUser(String username) {
        return userMapper.findByUsername(username);
    }
    
    public boolean updateUserInfo(Long userId, User userInfo) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return false;
        }
        
        if (userInfo.getNickname() != null) {
            user.setNickname(userInfo.getNickname());
        }
        if (userInfo.getEmail() != null) {
            if (!EMAIL_PATTERN.matcher(userInfo.getEmail()).matches()) {
                throw new RuntimeException("邮箱格式不正确");
            }
            user.setEmail(userInfo.getEmail());
        }
        if (userInfo.getPhone() != null) {
            if (!PHONE_PATTERN.matcher(userInfo.getPhone()).matches()) {
                throw new RuntimeException("手机号格式不正确");
            }
            user.setPhone(userInfo.getPhone());
        }
        if (userInfo.getAvatar() != null) {
            user.setAvatar(userInfo.getAvatar());
        }
        
        user.setUpdateTime(LocalDateTime.now());
        return userMapper.update(user) > 0;
    }
    
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return false;
        }
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        
        if (newPassword == null || newPassword.length() < 6) {
            throw new RuntimeException("新密码长度至少6位");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        return userMapper.update(user) > 0;
    }
}
