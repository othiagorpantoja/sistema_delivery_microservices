package com.delivery.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@TestPropertySource(properties = {
    "eureka.client.enabled=false",
    "spring.cloud.discovery.enabled=false"
})
public class ApiGatewayIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Test
    void testGatewayRoutes() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        // Teste de roteamento para user-service
        mockMvc.perform(get("/api/users/health"))
                .andExpect(status().isOk());

        // Teste de roteamento para order-service
        mockMvc.perform(get("/api/orders/health"))
                .andExpect(status().isOk());

        // Teste de roteamento para payment-service
        mockMvc.perform(get("/api/payments/health"))
                .andExpect(status().isOk());

        // Teste de roteamento para delivery-service
        mockMvc.perform(get("/api/deliveries/health"))
                .andExpect(status().isOk());

        // Teste de roteamento para notification-service
        mockMvc.perform(get("/api/notifications/health"))
                .andExpect(status().isOk());
    }

    @Test
    void testGatewayCors() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        mockMvc.perform(get("/api/users/health")
                .header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Origin"));
    }
}
