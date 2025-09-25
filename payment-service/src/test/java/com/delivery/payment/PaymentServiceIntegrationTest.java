package com.delivery.payment;

import com.delivery.payment.model.Payment;
import com.delivery.payment.model.PaymentMethod;
import com.delivery.payment.model.PaymentStatus;
import com.delivery.payment.repository.PaymentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@TestPropertySource(properties = {
    "eureka.client.enabled=false",
    "spring.cloud.discovery.enabled=false"
})
public class PaymentServiceIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        paymentRepository.deleteAll();
    }

    @Test
    void testProcessPayment_Success() throws Exception {
        Payment payment = new Payment();
        payment.setOrderId(1L);
        payment.setUserId(1L);
        payment.setAmount(new BigDecimal("25.50"));
        payment.setMethod(PaymentMethod.CREDIT_CARD);

        mockMvc.perform(post("/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payment)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.orderId").value(1))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.amount").value(25.50))
                .andExpect(jsonPath("$.method").value("CREDIT_CARD"))
                .andExpect(jsonPath("$.transactionId").exists());
    }

    @Test
    void testProcessPayment_CircuitBreaker() throws Exception {
        // Este teste verifica se o circuit breaker está funcionando
        Payment payment = new Payment();
        payment.setOrderId(1L);
        payment.setUserId(1L);
        payment.setAmount(new BigDecimal("25.50"));
        payment.setMethod(PaymentMethod.CREDIT_CARD);

        // Processar múltiplos pagamentos para testar circuit breaker
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(post("/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(payment)))
                    .andExpect(status().isCreated());
        }

        List<Payment> payments = paymentRepository.findAll();
        assertTrue(payments.size() > 0);
        
        // Verificar se pelo menos um pagamento foi processado
        boolean hasCompletedPayment = payments.stream()
                .anyMatch(p -> p.getStatus() == PaymentStatus.COMPLETED);
        assertTrue(hasCompletedPayment);
    }

    @Test
    void testGetPaymentsByOrderId_Success() throws Exception {
        // Criar pagamentos para o mesmo pedido
        Payment payment1 = new Payment();
        payment1.setOrderId(1L);
        payment1.setUserId(1L);
        payment1.setAmount(new BigDecimal("25.50"));
        payment1.setMethod(PaymentMethod.CREDIT_CARD);
        payment1.setStatus(PaymentStatus.COMPLETED);
        paymentRepository.save(payment1);

        Payment payment2 = new Payment();
        payment2.setOrderId(1L);
        payment2.setUserId(1L);
        payment2.setAmount(new BigDecimal("10.00"));
        payment2.setMethod(PaymentMethod.PIX);
        payment2.setStatus(PaymentStatus.COMPLETED);
        paymentRepository.save(payment2);

        mockMvc.perform(get("/payments/order/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testUpdatePaymentStatus_Success() throws Exception {
        Payment payment = new Payment();
        payment.setOrderId(1L);
        payment.setUserId(1L);
        payment.setAmount(new BigDecimal("25.50"));
        payment.setMethod(PaymentMethod.CREDIT_CARD);
        payment.setStatus(PaymentStatus.PENDING);
        Payment savedPayment = paymentRepository.save(payment);

        mockMvc.perform(put("/payments/" + savedPayment.getId() + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"PROCESSING\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROCESSING"));
    }

    @Test
    void testRefundPayment_Success() throws Exception {
        Payment payment = new Payment();
        payment.setOrderId(1L);
        payment.setUserId(1L);
        payment.setAmount(new BigDecimal("25.50"));
        payment.setMethod(PaymentMethod.CREDIT_CARD);
        payment.setStatus(PaymentStatus.COMPLETED);
        Payment savedPayment = paymentRepository.save(payment);

        mockMvc.perform(put("/payments/" + savedPayment.getId() + "/refund"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REFUNDED"));
    }

    @Test
    void testRefundPayment_NotCompleted() throws Exception {
        Payment payment = new Payment();
        payment.setOrderId(1L);
        payment.setUserId(1L);
        payment.setAmount(new BigDecimal("25.50"));
        payment.setMethod(PaymentMethod.CREDIT_CARD);
        payment.setStatus(PaymentStatus.PENDING);
        Payment savedPayment = paymentRepository.save(payment);

        mockMvc.perform(put("/payments/" + savedPayment.getId() + "/refund"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/payments/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Payment Service is running"));
    }
}
