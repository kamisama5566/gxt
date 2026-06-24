package com.guangxi.guangxitravel.service;



import com.guangxi.guangxitravel.entity.User;
import com.guangxi.guangxitravel.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public List<User> getAllUsers() {
        List<User> users = userMapper.findAll();
        users.forEach(user -> user.setPassword(null));
        return users;
    }
    
    public User getUserById(Long id) {
        User user = userMapper.findById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
    
    public void updateUserRole(Long id, String role) {
        if (!"admin".equals(role) && !"user".equals(role) && !"管理员".equals(role)) {
            throw new RuntimeException("无效的角色");
        }
        userMapper.updateRole(id, role);
    }

    public void toggleUserStatus(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        int newStatus = (user.getStatus() != null && user.getStatus() == 0) ? 1 : 0;
        userMapper.updateStatus(id, newStatus);
    }

    public void deleteUser(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if ("admin".equals(user.getRole()) || "管理员".equals(user.getRole())) {
            throw new RuntimeException("不能删除管理员账户");
        }
        userMapper.deleteById(id);
    }

    public int getUserCount() {
        return userMapper.countAll();
    }
}
