package com.delivery.order;

import com.delivery.order.model.Order;
import com.delivery.order.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.cloud.contract.stubrunner.spring.StubRunnerProperties;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@AutoConfigureStubRunner(
    stubsMode = StubRunnerProperties.StubsMode.LOCAL,
    ids = "com.delivery:user-service:+:stubs:8081"
)
@TestPropertySource(properties = {
    "eureka.client.enabled=false",
    "spring.cloud.discovery.enabled=false"
})
public class OrderServiceContractTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;
    private RestTemplate restTemplate;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        restTemplate = new RestTemplate();
    }

    @Test
    void testCreateOrderWithValidUser_ContractTest() throws Exception {
        // Este teste verifica se o contrato entre order-service e user-service está funcionando
        // O stub do user-service será usado para simular a resposta
        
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
    void testUserServiceStub() {
        // Teste direto do stub do user-service
        User user = restTemplate.getForObject("http://localhost:8081/users/1", User.class);
        
        assert user != null;
        assert user.getId().equals(1L);
        assert user.getName().equals("João Silva");
        assert user.getEmail().equals("joao@example.com");
    }
}
