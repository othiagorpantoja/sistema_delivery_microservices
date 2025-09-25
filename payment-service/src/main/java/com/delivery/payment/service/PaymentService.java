package com.delivery.payment.service;

import com.delivery.payment.model.Payment;
import com.delivery.payment.model.PaymentStatus;
import com.delivery.payment.repository.PaymentRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }
    
    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }
    
    public List<Payment> getPaymentsByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }
    
    public List<Payment> getPaymentsByUserId(Long userId) {
        return paymentRepository.findByUserId(userId);
    }
    
    public List<Payment> getPaymentsByStatus(PaymentStatus status) {
        return paymentRepository.findByStatus(status);
    }
    
    @CircuitBreaker(name = "payment-service", fallbackMethod = "processPaymentFallback")
    public Payment processPayment(Payment payment) {
        // Simular processamento de pagamento
        try {
            // Simular delay de processamento
            Thread.sleep(1000);
            
            // Simular sucesso (90% das vezes)
            if (Math.random() > 0.1) {
                payment.setStatus(PaymentStatus.COMPLETED);
                payment.setTransactionId(UUID.randomUUID().toString());
            } else {
                payment.setStatus(PaymentStatus.FAILED);
            }
            
            return paymentRepository.save(payment);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            payment.setStatus(PaymentStatus.FAILED);
            return paymentRepository.save(payment);
        }
    }
    
    public Payment updatePaymentStatus(Long id, PaymentStatus status) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pagamento não encontrado"));
        
        payment.setStatus(status);
        return paymentRepository.save(payment);
    }
    
    public Payment refundPayment(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pagamento não encontrado"));
        
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new RuntimeException("Apenas pagamentos completos podem ser reembolsados");
        }
        
        payment.setStatus(PaymentStatus.REFUNDED);
        return paymentRepository.save(payment);
    }
    
    public void deletePayment(Long id) {
        if (!paymentRepository.existsById(id)) {
            throw new RuntimeException("Pagamento não encontrado");
        }
        paymentRepository.deleteById(id);
    }
    
    // Fallback method para quando há falha no processamento
    public Payment processPaymentFallback(Payment payment, Exception ex) {
        payment.setStatus(PaymentStatus.FAILED);
        return paymentRepository.save(payment);
    }
}
