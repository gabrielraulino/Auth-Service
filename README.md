# Auth Service

Serviço responsável por **autenticação e geração de tokens JWT**. É o serviço central de autenticação do sistema de microserviços.

## 📋 Visão Geral

O Auth Service é responsável por:

- ✅ Registro de novos usuários
- ✅ Login e autenticação
- ✅ Geração de tokens JWT
- ✅ Validação de tokens JWT
- ✅ Fornecimento de informações do usuário autenticado
- ✅ Suporte para criação de usuários admin (via admin key)

## 🚀 Executando

### Com Docker Compose

```bash
docker-compose up -d auth-service
```

### Localmente

```bash
cd auth
mvn spring-boot:run
```

**Dependências**: Service Discovery (Eureka) e User Service devem estar rodando.

## 🌐 Acesso

- **Base URL**: http://localhost:8085
- **Porta padrão**: 8085
- **Swagger UI** (via Gateway): http://localhost:8080/auth/swagger-ui.html

## 📡 Endpoints

### POST /auth/register

Registra um novo usuário e retorna um token JWT.

**Request:**
```json
{
  "name": "João Silva",
  "email": "joao@example.com",
  "password": "senha123",
  "adminKey": "admin-secret-key"  // Opcional, para criar admin
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "email": "joao@example.com",
  "role": "USER"
}
```

### POST /auth/login

Autentica um usuário existente e retorna um token JWT.

**Request:**
```json
{
  "email": "joao@example.com",
  "password": "senha123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "email": "joao@example.com",
  "role": "USER"
}
```

### POST /auth/validate

Valida um token JWT e retorna informações do token.

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "email": "joao@example.com",
  "role": "USER"
}
```

### GET /auth/current-user

Retorna informações do usuário autenticado (usado pelo API Gateway).

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "userId": 1,
  "email": "joao@example.com",
  "role": "USER"
}
```

## 🔐 Autenticação

### JWT Token

O token JWT contém:

- `sub`: Email do usuário
- `userId`: ID do usuário
- `role`: Role do usuário (USER, ADMIN)
- `exp`: Data de expiração

### Admin Key

Para criar um usuário admin, forneça o `adminKey` no registro:

```json
{
  "name": "Admin User",
  "email": "admin@example.com",
  "password": "senha123",
  "adminKey": "admin-secret-key"
}
```

Configure a admin key via variável de ambiente: `ADMIN_KEY`

## 🔗 Comunicação com Outros Serviços

### User Service

O Auth Service comunica-se com o User Service via **Feign Client** para:

- Criar novos usuários (`POST /users`)
- Validar credenciais (`POST /users/validate-credentials`)
- Buscar usuário por email (`GET /users/email/{email}`)

**Autenticação**: Service-to-Service usando header `X-Service-Secret`

## ⚙️ Configuração

### application.properties

```properties
spring.application.name=auth
server.port=8085

# Eureka
eureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/

# JWT
jwt.secret=${JWT_SECRET}
jwt.expiration=${JWT_EXPIRATION:86400000}  # 24 horas

# Admin Key
app.admin.key=${ADMIN_KEY:admin-secret-key}

# Service-to-Service Authentication
app.service.secret=${SERVICE_SECRET}
```

### Variáveis de Ambiente

- `AUTH_SERVICE_PORT`: Porta do serviço (padrão: 8085)
- `JWT_SECRET`: Secret para assinar tokens JWT (obrigatório)
- `JWT_EXPIRATION`: Tempo de expiração em ms (padrão: 86400000 = 24h)
- `ADMIN_KEY`: Chave para criação de usuários admin
- `SERVICE_SECRET`: Secret compartilhado para comunicação entre serviços
- `EUREKA_SERVER_URL`: URL do Eureka Server

## 📁 Estrutura do Projeto

```
auth/
├── src/main/java/com/ms/auth/
│   ├── AuthApplication.java
│   ├── controller/
│   │   └── AuthController.java        # Endpoints REST
│   ├── service/
│   │   ├── AuthService.java           # Lógica de negócio
│   │   └── JwtService.java            # Geração e validação de JWT
│   ├── client/
│   │   └── UserServiceClient.java     # Feign Client para User Service
│   ├── dto/
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── AuthResponse.java
│   │   └── CurrentUserDTO.java
│   ├── config/
│   │   └── SecurityConfig.java        # Configuração de segurança
│   └── exception/
│       ├── InvalidCredentialsException.java
│       └── InvalidAdminKeyException.java
└── src/main/resources/
    └── application.properties
```

## 🔑 Componentes Principais

### AuthService

Lógica de negócio principal:

- `register()`: Registra novo usuário via User Service
- `login()`: Autentica usuário e gera token
- `validateToken()`: Valida token JWT
- `getCurrentUser()`: Retorna informações do usuário do token

### JwtService

Serviço para manipulação de tokens JWT:

- `generateToken()`: Gera novo token JWT
- `validateToken()`: Valida token
- `extractEmail()`, `extractRole()`, `extractUserId()`: Extrai informações do token
- `isTokenExpired()`: Verifica se token expirou

### UserServiceClient

Cliente Feign para comunicação com User Service:

- `createUser()`: Cria novo usuário
- `validateCredentials()`: Valida email e senha
- `getUserByEmail()`: Busca usuário por email

## 🛠️ Tecnologias

- **Spring Boot 3.5.8**
- **Spring Security** - Segurança
- **JJWT** - Geração e validação de JWT
- **Spring Cloud OpenFeign** - Comunicação com User Service
- **Spring Cloud Netflix Eureka Client** - Service Discovery

## 📝 Exemplos de Uso

### Registrar Usuário Comum

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João Silva",
    "email": "joao@example.com",
    "password": "senha123"
  }'
```

### Registrar Usuário Admin

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Admin User",
    "email": "admin@example.com",
    "password": "senha123",
    "adminKey": "admin-secret-key"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "joao@example.com",
    "password": "senha123"
  }'
```

### Validar Token

```bash
curl -X POST http://localhost:8080/auth/validate \
  -H "Authorization: Bearer <seu-token>"
```

## 🔒 Segurança

### Em Produção

⚠️ **IMPORTANTE**:

1. Use um `JWT_SECRET` forte (mínimo 256 bits)
2. Configure `JWT_EXPIRATION` apropriado
3. Proteja a `ADMIN_KEY`
4. Use `SERVICE_SECRET` forte para comunicação entre serviços
5. Considere implementar refresh tokens

---

**🔐 Serviço central de autenticação do sistema**

