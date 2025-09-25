package com.delivery.order;

import com.delivery.order.model.Order;
import com.delivery.order.model.OrderStatus;
import com.delivery.order.repository.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@TestPropertySource(properties = {
    "eureka.client.enabled=false",
    "spring.cloud.discovery.enabled=false"
})
public class OrderServiceIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private com.delivery.order.client.UserClient userClient;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        orderRepository.deleteAll();
    }

    @Test
    void testCreateOrder_Success() throws Exception {
        // Mock do UserClient
        com.delivery.order.model.User mockUser = new com.delivery.order.model.User();
        mockUser.setId(1L);
        mockUser.setName("João Silva");
        mockUser.setEmail("joao@example.com");
        when(userClient.getUserById(1L)).thenReturn(mockUser);

        Order order = new Order();
        order.setUserId(1L);
        order.setTotal(new BigDecimal("25.50"));
        order.setDeliveryAddress("Rua das Flores, 123");

        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.total").value(25.50))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void testCreateOrder_UserNotFound() throws Exception {
        // Mock do UserClient retornando null (usuário não encontrado)
        when(userClient.getUserById(1L)).thenReturn(null);

        Order order = new Order();
        order.setUserId(1L);
        order.setTotal(new BigDecimal("25.50"));
        order.setDeliveryAddress("Rua das Flores, 123");

        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateOrderStatus_Success() throws Exception {
        Order order = new Order();
        order.setUserId(1L);
        order.setTotal(new BigDecimal("25.50"));
        order.setDeliveryAddress("Rua das Flores, 123");
        order.setStatus(OrderStatus.PENDING);
        Order savedOrder = orderRepository.save(order);

        mockMvc.perform(put("/orders/" + savedOrder.getId() + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"CONFIRMED\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void testGetOrdersByUserId_Success() throws Exception {
        // Criar pedidos para o usuário
        Order order1 = new Order();
        order1.setUserId(1L);
        order1.setTotal(new BigDecimal("25.50"));
        order1.setDeliveryAddress("Rua das Flores, 123");
        orderRepository.save(order1);

        Order order2 = new Order();
        order2.setUserId(1L);
        order2.setTotal(new BigDecimal("35.75"));
        order2.setDeliveryAddress("Rua das Palmeiras, 456");
        orderRepository.save(order2);

        mockMvc.perform(get("/orders/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testGetOrdersByStatus_Success() throws Exception {
        // Criar pedidos com status diferentes
        Order order1 = new Order();
        order1.setUserId(1L);
        order1.setTotal(new BigDecimal("25.50"));
        order1.setDeliveryAddress("Rua das Flores, 123");
        order1.setStatus(OrderStatus.PENDING);
        orderRepository.save(order1);

        Order order2 = new Order();
        order2.setUserId(2L);
        order2.setTotal(new BigDecimal("35.75"));
        order2.setDeliveryAddress("Rua das Palmeiras, 456");
        order2.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order2);

        mockMvc.perform(get("/orders/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void testDeleteOrder_Success() throws Exception {
        Order order = new Order();
        order.setUserId(1L);
        order.setTotal(new BigDecimal("25.50"));
        order.setDeliveryAddress("Rua das Flores, 123");
        Order savedOrder = orderRepository.save(order);

        mockMvc.perform(delete("/orders/" + savedOrder.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/orders/" + savedOrder.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/orders/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Order Service is running"));
    }
}
