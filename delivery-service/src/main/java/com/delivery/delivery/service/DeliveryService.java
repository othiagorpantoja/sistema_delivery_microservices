package com.delivery.delivery.service;

import com.delivery.delivery.model.Delivery;
import com.delivery.delivery.model.DeliveryStatus;
import com.delivery.delivery.repository.DeliveryRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class DeliveryService {
    
    @Autowired
    private DeliveryRepository deliveryRepository;
    
    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }
    
    public Optional<Delivery> getDeliveryById(Long id) {
        return deliveryRepository.findById(id);
    }
    
    public List<Delivery> getDeliveriesByOrderId(Long orderId) {
        return deliveryRepository.findByOrderId(orderId);
    }
    
    public List<Delivery> getDeliveriesByUserId(Long userId) {
        return deliveryRepository.findByUserId(userId);
    }
    
    public List<Delivery> getDeliveriesByDeliveryPersonId(Long deliveryPersonId) {
        return deliveryRepository.findByDeliveryPersonId(deliveryPersonId);
    }
    
    public List<Delivery> getDeliveriesByStatus(DeliveryStatus status) {
        return deliveryRepository.findByStatus(status);
    }
    
    @CircuitBreaker(name = "delivery-service", fallbackMethod = "createDeliveryFallback")
    public Delivery createDelivery(Delivery delivery) {
        // Simular cálculo de tempo estimado baseado na distância
        delivery.setEstimatedTime(calculateEstimatedTime(delivery.getPickupAddress(), 
                                                        delivery.getDeliveryAddress()));
        
        return deliveryRepository.save(delivery);
    }
    
    public Delivery updateDeliveryStatus(Long id, DeliveryStatus status) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entrega não encontrada"));
        
        LocalDateTime now = LocalDateTime.now();
        
        switch (status) {
            case PICKED_UP:
                delivery.setPickedUpAt(now);
                break;
            case DELIVERED:
                delivery.setDeliveredAt(now);
                if (delivery.getPickedUpAt() != null) {
                    long actualMinutes = ChronoUnit.MINUTES.between(
                        delivery.getPickedUpAt(), now);
                    delivery.setActualTime((int) actualMinutes);
                }
                break;
        }
        
        delivery.setStatus(status);
        return deliveryRepository.save(delivery);
    }
    
    public Delivery assignDeliveryPerson(Long id, Long deliveryPersonId) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entrega não encontrada"));
        
        delivery.setDeliveryPersonId(deliveryPersonId);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        
        return deliveryRepository.save(delivery);
    }
    
    public void deleteDelivery(Long id) {
        if (!deliveryRepository.existsById(id)) {
            throw new RuntimeException("Entrega não encontrada");
        }
        deliveryRepository.deleteById(id);
    }
    
    private Integer calculateEstimatedTime(String pickupAddress, String deliveryAddress) {
        // Simular cálculo de tempo baseado em endereços
        // Em um sistema real, isso usaria APIs de geocoding e roteamento
        return 30 + (int)(Math.random() * 30); // 30-60 minutos
    }
    
    // Fallback method para quando há falha no processamento
    public Delivery createDeliveryFallback(Delivery delivery, Exception ex) {
        delivery.setStatus(DeliveryStatus.FAILED);
        return deliveryRepository.save(delivery);
    }
}
