package com.delivery.user;

import com.delivery.user.model.User;
import com.delivery.user.repository.UserRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@TestPropertySource(properties = {
    "eureka.client.enabled=false",
    "spring.cloud.discovery.enabled=false"
})
public class UserServiceIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        userRepository.deleteAll();
    }

    @Test
    void testCreateUser_Success() throws Exception {
        User user = new User();
        user.setName("João Silva");
        user.setEmail("joao@example.com");
        user.setPhone("11999999999");
        user.setAddress("Rua das Flores, 123");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("João Silva"))
                .andExpect(jsonPath("$.email").value("joao@example.com"));
    }

    @Test
    void testCreateUser_DuplicateEmail() throws Exception {
        // Criar primeiro usuário
        User user1 = new User();
        user1.setName("João Silva");
        user1.setEmail("joao@example.com");
        user1.setPhone("11999999999");
        user1.setAddress("Rua das Flores, 123");
        userRepository.save(user1);

        // Tentar criar segundo usuário com mesmo email
        User user2 = new User();
        user2.setName("Maria Santos");
        user2.setEmail("joao@example.com");
        user2.setPhone("11888888888");
        user2.setAddress("Rua das Palmeiras, 456");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user2)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetUserById_Success() throws Exception {
        User user = new User();
        user.setName("João Silva");
        user.setEmail("joao@example.com");
        user.setPhone("11999999999");
        user.setAddress("Rua das Flores, 123");
        User savedUser = userRepository.save(user);

        mockMvc.perform(get("/users/" + savedUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId()))
                .andExpect(jsonPath("$.name").value("João Silva"));
    }

    @Test
    void testGetUserById_NotFound() throws Exception {
        mockMvc.perform(get("/users/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateUser_Success() throws Exception {
        User user = new User();
        user.setName("João Silva");
        user.setEmail("joao@example.com");
        user.setPhone("11999999999");
        user.setAddress("Rua das Flores, 123");
        User savedUser = userRepository.save(user);

        user.setName("João Santos");
        user.setPhone("11888888888");

        mockMvc.perform(put("/users/" + savedUser.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("João Santos"))
                .andExpect(jsonPath("$.phone").value("11888888888"));
    }

    @Test
    void testDeleteUser_Success() throws Exception {
        User user = new User();
        user.setName("João Silva");
        user.setEmail("joao@example.com");
        user.setPhone("11999999999");
        user.setAddress("Rua das Flores, 123");
        User savedUser = userRepository.save(user);

        mockMvc.perform(delete("/users/" + savedUser.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/users/" + savedUser.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/users/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("User Service is running"));
    }
}
