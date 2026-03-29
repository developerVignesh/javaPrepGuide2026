[⬅️ Back to Index](../../README.md)

# Set 10: Microservices Architecture
## Batch 94: Discovery, Gateway, Config (Questions 41-55)

---

## 41. What is service discovery in microservices?

### 1. ðŸ” Scenario & Requirements
In a dynamic cloud environment, service instances (IPs and Ports) change constantly due to auto-scaling or restarts. 
**Goal**: Find the address of "Order Service" without hard-coding its IP.

### 2. ðŸ—ï¸ High-Level Diagram
```mermaid
graph TD
    Svc[Service Instance] -->|Register| Registry{Service Registry: Eureka}
    Client[Client Svc] -->|Query| Registry
    Registry -->|Return IP:Port| Client
    Client -->|Direct Call| Svc
```

---

## 45. What is an API Gateway and why is it useful?

### 1. ðŸ“Œ Concept
A single entry point for all clients. It handles cross-cutting concerns before routing the request to the internal microservice.

### 2. ðŸ—ï¸ High-Level Diagram
```mermaid
graph LR
    Client[User Browser/Mobile] --> Gateway[API Gateway]
    Gateway -->|Forward| Order[Order Service]
    Gateway -->|Forward| User[User Service]
    Gateway -->|Forward| Pay[Payment Service]
```

### 3. ðŸ›¡ï¸ Responsibilities
- **Authentication/Authorization**: Verify JWT/OIDC once.
- **Rate Limiting**: Prevent DDoS or abuse.
- **Request/Response Transformation**: Change headers or body format.
- **Service Discovery Integration**: Route by service name, not IP.

---

## 47. What should NOT be placed in API Gateway?

### 1. âš–ï¸ Senior Decision
**Aggregated Business Logic.**
- **Don't**: Process an order, calculate taxes, or perform DB joins inside the gateway.
- **Why**: It becomes a "Fat Gateway" (Monolith in disguise) that is hard to scale and deploy independently. Keep the gateway **Stateless and Business-Agnostic.**

---

## 49. What is Spring Cloud Config?

### 1. ðŸ“Œ Concept
A centralized configuration server that stores your application properties (`yaml`/`properties`) in a Git repository or database.

### 2. ðŸ—ï¸ Advantages
- **Hot-reload**: Change properties without restarting the microservices (via `@RefreshScope`).
- **Audit**: Every config change is tracked in Git.
- **Consistency**: All instances of "User Service" share the exact same configuration.

---

## 52. How do you handle secrets (DB passwords, API keys) in microservices?

### 1. ðŸ›¡ï¸ Security Strategy
1. **Never commit to Git**: Config files should use placeholders `${DB_PASSWORD}`.
2. **Environment Variables**: Inject secrets into the container at runtime (Docker/K8s).
3. **Vaults**: Use tools like **HashiCorp Vault** or **AWS Secrets Manager**.
4. **Spring Cloud Config + Vault**: Spring Cloud Config can transparently fetch encrypted secrets from Vault.

---

## 55. How do you version API contracts in microservices?

### 1. ðŸ—ï¸ Standard Patterns (Comparison)
- **Path Versioning**: `/api/v1/orders`. (Most common, easiest for caching).
- **Header Versioning**: `Accept: application/vnd.mycompany.v1+json`. (Cleaner URLs, but harder for some proxies).
- **Query Parameter**: `/api/orders?version=1`.

### 2. âš–ï¸ Senior Rule
**Backward Compatibility is King.** Always support `v1` while rolling out `v2`. Never break consumers without a migration period and proactive warnings.

---
[⬅️ Back to Index](../../README.md)
