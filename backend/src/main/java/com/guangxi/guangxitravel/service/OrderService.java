package com.guangxi.guangxitravel.service;



import com.guangxi.guangxitravel.entity.Order;
import com.guangxi.guangxitravel.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    
    @Autowired
    private OrderMapper orderMapper;
    
    public List<Order> getOrdersByUserId(Long userId) {
        return orderMapper.findByUserId(userId);
    }
    
    public List<Order> getAllOrders() {
        return orderMapper.findAll();
    }
    
    public Order getOrderById(Long id) {
        return orderMapper.findById(id);
    }
    
    public Order createOrder(Order order) {
        order.setOrderNo(generateOrderNo());
        order.setStatus(0); // 待支付
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);
        return order;
    }
    
    public void payOrder(Long id) {
        orderMapper.updateStatus(id, 1); // 已支付
    }
    
    public void cancelOrder(Long id) {
        orderMapper.updateStatus(id, 2); // 已取消
    }
    
    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}
