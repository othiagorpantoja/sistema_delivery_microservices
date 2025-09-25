package com.delivery.order.client;

import com.delivery.order.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserClientFallback implements UserClient {
    
    @Override
    public User getUserById(Long id) {
        // Retorna um usuário padrão quando o serviço está indisponível
        User defaultUser = new User();
        defaultUser.setId(id);
        defaultUser.setName("Usuário Indisponível");
        defaultUser.setEmail("unavailable@example.com");
        defaultUser.setPhone("0000000000");
        defaultUser.setAddress("Endereço não disponível");
        return defaultUser;
    }
}
