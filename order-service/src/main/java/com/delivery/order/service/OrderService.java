package com.delivery.order.service;

import com.delivery.order.client.UserClient;
import com.delivery.order.model.Order;
import com.delivery.order.model.OrderStatus;
import com.delivery.order.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserClient userClient;
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }
    
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }
    
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
    
    @CircuitBreaker(name = "user-service", fallbackMethod = "createOrderFallback")
    @Retry(name = "user-service")
    public Order createOrder(Order order) {
        // Verificar se o usuário existe
        userClient.getUserById(order.getUserId());
        
        return orderRepository.save(order);
    }
    
    public Order updateOrderStatus(Long id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
        
        order.setStatus(status);
        return orderRepository.save(order);
    }
    
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Pedido não encontrado");
        }
        orderRepository.deleteById(id);
    }
    
    // Fallback method para quando o user-service estiver indisponível
    public Order createOrderFallback(Order order, Exception ex) {
        // Log do erro
        System.err.println("User service unavailable, creating order without validation: " + ex.getMessage());
        
        // Criar pedido mesmo sem validação do usuário
        return orderRepository.save(order);
    }
}
