package com.delivery.notification.service;

import com.delivery.notification.model.Notification;
import com.delivery.notification.model.NotificationStatus;
import com.delivery.notification.repository.NotificationRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }
    
    public Optional<Notification> getNotificationById(Long id) {
        return notificationRepository.findById(id);
    }
    
    public List<Notification> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByUserId(userId);
    }
    
    public List<Notification> getNotificationsByStatus(NotificationStatus status) {
        return notificationRepository.findByStatus(status);
    }
    
    @CircuitBreaker(name = "notification-service", fallbackMethod = "sendNotificationFallback")
    public Notification sendNotification(Notification notification) {
        try {
            // Simular envio de notificação (email, SMS, push notification)
            Thread.sleep(500); // Simular delay de envio
            
            // Simular sucesso (95% das vezes)
            if (Math.random() > 0.05) {
                notification.setStatus(NotificationStatus.SENT);
                notification.setSentAt(LocalDateTime.now());
            } else {
                notification.setStatus(NotificationStatus.FAILED);
            }
            
            return notificationRepository.save(notification);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            notification.setStatus(NotificationStatus.FAILED);
            return notificationRepository.save(notification);
        }
    }
    
    public Notification markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notificação não encontrada"));
        
        notification.setStatus(NotificationStatus.READ);
        notification.setReadAt(LocalDateTime.now());
        
        return notificationRepository.save(notification);
    }
    
    public void deleteNotification(Long id) {
        if (!notificationRepository.existsById(id)) {
            throw new RuntimeException("Notificação não encontrada");
        }
        notificationRepository.deleteById(id);
    }
    
    // Fallback method para quando há falha no envio
    public Notification sendNotificationFallback(Notification notification, Exception ex) {
        notification.setStatus(NotificationStatus.FAILED);
        return notificationRepository.save(notification);
    }
}
