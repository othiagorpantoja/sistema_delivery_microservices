package com.delivery.delivery.repository;

import com.delivery.delivery.model.Delivery;
import com.delivery.delivery.model.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findByOrderId(Long orderId);
    List<Delivery> findByUserId(Long userId);
    List<Delivery> findByDeliveryPersonId(Long deliveryPersonId);
    List<Delivery> findByStatus(DeliveryStatus status);
}
