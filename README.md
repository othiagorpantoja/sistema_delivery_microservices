# Sistema de Delivery com Microserviços

Sistema completo de delivery implementado com arquitetura de microserviços usando Spring Cloud.

## 🏗️ Arquitetura

O sistema é composto pelos seguintes microserviços:

- **Eureka Server** (8761) - Service Discovery
- **API Gateway** (8080) - Gateway principal com roteamento e circuit breakers
- **User Service** (8081) - Gerenciamento de usuários
- **Order Service** (8082) - Gerenciamento de pedidos
- **Payment Service** (8083) - Processamento de pagamentos
- **Delivery Service** (8084) - Gerenciamento de entregas
- **Notification Service** (8085) - Sistema de notificações

## 🚀 Tecnologias Utilizadas

- **Spring Boot 3.2.0**
- **Spring Cloud 2023.0.0**
- **Spring Cloud Gateway** - API Gateway
- **Netflix Eureka** - Service Discovery
- **OpenFeign** - Cliente HTTP declarativo
- **Resilience4j** - Circuit Breaker e Retry
- **Spring Data JPA** - Persistência
- **H2 Database** - Banco em memória para desenvolvimento
- **Docker & Docker Compose** - Containerização
- **Maven** - Gerenciamento de dependências

## 🔧 Configurações Spring Cloud

### Service Discovery (Eureka)
```java
@Configuration
@EnableEurekaClient
public class MicroserviceConfig {
    
    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
```

### Circuit Breakers
```java
@CircuitBreaker(name = "user-service", fallbackMethod = "fallbackMethod")
@Retry(name = "user-service")
public User getUserById(Long id) {
    return userClient.getUserById(id);
}
```

### Clientes Feign
```java
@FeignClient(name = "user-service", fallback = UserClientFallback.class)
public interface UserClient {
    @GetMapping("/users/{id}")
    User getUserById(@PathVariable("id") Long id);
}
```

## 🐳 Executando com Docker

### Pré-requisitos
- Docker e Docker Compose instalados
- Java 17+ (para desenvolvimento local)

### Build e Execução
```bash
# Tornar scripts executáveis
chmod +x *.sh

# Build de todos os serviços
./build.sh

# Iniciar todos os serviços
./start.sh

# Parar todos os serviços
./stop.sh

# Executar testes
./test.sh
```

### Execução Manual
```bash
# Build das imagens Docker
docker-compose build

# Iniciar serviços
docker-compose up -d

# Verificar status
docker-compose ps

# Ver logs
docker-compose logs -f [service-name]
```

## 🌐 URLs dos Serviços

- **Eureka Dashboard**: http://localhost:8761 (admin/admin123)
- **API Gateway**: http://localhost:8080
- **User Service**: http://localhost:8081
- **Order Service**: http://localhost:8082
- **Payment Service**: http://localhost:8083
- **Delivery Service**: http://localhost:8084
- **Notification Service**: http://localhost:8085

## 📊 Health Checks

```bash
# Via API Gateway
curl http://localhost:8080/api/users/health
curl http://localhost:8080/api/orders/health
curl http://localhost:8080/api/payments/health
curl http://localhost:8080/api/deliveries/health
curl http://localhost:8080/api/notifications/health

# Direto nos serviços
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health
curl http://localhost:8085/actuator/health
```

## 🧪 Testes

### Testes de Integração
O projeto inclui testes de integração complexos para cada microserviço:

- **UserServiceIntegrationTest** - Testa CRUD de usuários
- **OrderServiceIntegrationTest** - Testa criação de pedidos com validação de usuário
- **OrderServiceContractTest** - Testa contratos entre serviços usando Spring Cloud Contract
- **PaymentServiceIntegrationTest** - Testa processamento de pagamentos e circuit breakers
- **ApiGatewayIntegrationTest** - Testa roteamento e CORS do gateway

### Executar Testes
```bash
# Todos os testes
./test.sh

# Teste específico
cd user-service && mvn test
```

## 🔄 Fluxo de Funcionamento

1. **Usuário** cria conta no User Service
2. **Usuário** faz pedido no Order Service (valida usuário via Feign)
3. **Sistema** processa pagamento no Payment Service
4. **Sistema** agenda entrega no Delivery Service
5. **Sistema** envia notificações via Notification Service
6. **API Gateway** roteia todas as requisições com circuit breakers

## 🛡️ Circuit Breakers

Cada serviço possui circuit breakers configurados:

- **User Service**: 50% failure rate, 30s timeout
- **Order Service**: 50% failure rate, 30s timeout  
- **Payment Service**: 40% failure rate, 45s timeout
- **Delivery Service**: 50% failure rate, 30s timeout
- **Notification Service**: 60% failure rate, 20s timeout

## 📝 Exemplos de Uso

### Criar Usuário
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João Silva",
    "email": "joao@example.com",
    "phone": "11999999999",
    "address": "Rua das Flores, 123"
  }'
```

### Criar Pedido
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "total": 25.50,
    "deliveryAddress": "Rua das Flores, 123"
  }'
```

### Processar Pagamento
```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "userId": 1,
    "amount": 25.50,
    "method": "CREDIT_CARD"
  }'
```

## 🔧 Desenvolvimento

### Estrutura do Projeto
```
sistema-delivery-microservices/
├── eureka-server/          # Service Discovery
├── api-gateway/            # API Gateway
├── user-service/           # Serviço de Usuários
├── order-service/          # Serviço de Pedidos
├── payment-service/        # Serviço de Pagamentos
├── delivery-service/       # Serviço de Entregas
├── notification-service/   # Serviço de Notificações
├── docker-compose.yml      # Orquestração Docker
└── README.md              # Documentação
```

### Configurações por Ambiente

- **development**: Configurações locais com H2
- **docker**: Configurações para containers
- **test**: Configurações para testes

## 📈 Monitoramento

- **Eureka Dashboard**: http://localhost:8761
- **Actuator Endpoints**: `/actuator/*` em cada serviço
- **Health Checks**: `/actuator/health` em cada serviço
- **Metrics**: `/actuator/metrics` em cada serviço

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.
