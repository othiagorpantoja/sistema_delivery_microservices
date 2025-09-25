package com.delivery.delivery.controller;

import com.delivery.delivery.model.Delivery;
import com.delivery.delivery.model.DeliveryStatus;
import com.delivery.delivery.service.DeliveryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/deliveries")
@CrossOrigin(origins = "*")
public class DeliveryController {
    
    @Autowired
    private DeliveryService deliveryService;
    
    @GetMapping
    public ResponseEntity<List<Delivery>> getAllDeliveries() {
        List<Delivery> deliveries = deliveryService.getAllDeliveries();
        return ResponseEntity.ok(deliveries);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Delivery> getDeliveryById(@PathVariable Long id) {
        Optional<Delivery> delivery = deliveryService.getDeliveryById(id);
        return delivery.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Delivery>> getDeliveriesByOrderId(@PathVariable Long orderId) {
        List<Delivery> deliveries = deliveryService.getDeliveriesByOrderId(orderId);
        return ResponseEntity.ok(deliveries);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Delivery>> getDeliveriesByUserId(@PathVariable Long userId) {
        List<Delivery> deliveries = deliveryService.getDeliveriesByUserId(userId);
        return ResponseEntity.ok(deliveries);
    }
    
    @GetMapping("/delivery-person/{deliveryPersonId}")
    public ResponseEntity<List<Delivery>> getDeliveriesByDeliveryPersonId(@PathVariable Long deliveryPersonId) {
        List<Delivery> deliveries = deliveryService.getDeliveriesByDeliveryPersonId(deliveryPersonId);
        return ResponseEntity.ok(deliveries);
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Delivery>> getDeliveriesByStatus(@PathVariable DeliveryStatus status) {
        List<Delivery> deliveries = deliveryService.getDeliveriesByStatus(status);
        return ResponseEntity.ok(deliveries);
    }
    
    @PostMapping
    public ResponseEntity<Delivery> createDelivery(@Valid @RequestBody Delivery delivery) {
        try {
            Delivery createdDelivery = deliveryService.createDelivery(delivery);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdDelivery);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<Delivery> updateDeliveryStatus(@PathVariable Long id, 
                                                       @RequestBody DeliveryStatus status) {
        try {
            Delivery updatedDelivery = deliveryService.updateDeliveryStatus(id, status);
            return ResponseEntity.ok(updatedDelivery);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}/assign")
    public ResponseEntity<Delivery> assignDeliveryPerson(@PathVariable Long id, 
                                                        @RequestBody Long deliveryPersonId) {
        try {
            Delivery assignedDelivery = deliveryService.assignDeliveryPerson(id, deliveryPersonId);
            return ResponseEntity.ok(assignedDelivery);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDelivery(@PathVariable Long id) {
        try {
            deliveryService.deleteDelivery(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Delivery Service is running");
    }
}
