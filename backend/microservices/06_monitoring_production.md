[⬅️ Back to Index](../../README.md)

# Set 10: Microservices Architecture
## Batch 97: Monitoring, Security, & Production (Questions 91-100)

---

## 92. What is distributed tracing?

### 1. ðŸ“Œ Concept
Tracking a single user request (The "Origin") as it travels through multiple microservices, allowing you to see the latency and errors at each hop.

### 2. ðŸ—ï¸ High-Level Diagram
```mermaid
graph LR
    User[User] -->|TraceID: 101| Gateway
    Gateway -->|TraceID: 101| Order[Order Svc]
    Order -->|TraceID: 101| Pay[Payment Svc]
    Order -->|TraceID: 101| Ship[Shipping Svc]
    Pay -->|Send Span| Collector[Zipkin / Jaeger]
    Ship -->|Send Span| Collector
```

---

## 96. How do you secure service-to-service communication?

### 1. ðŸ›¡ï¸ Security Strategy
1. **mTLS (Mutual TLS)**: Both services present certificates to each other. Even if a hacker gains access to the network, they cannot read the traffic. (Commonly managed by a **Service Mesh** like Istio).
2. **Tokens**: Passing a "Service Token" (JWT) in the headers.

---

## 97. What is token propagation in microservices?

### 1. ðŸ“Œ Concept
Forwarding the user's authentication token (e.g., JWT) from the Gateway to the downstream microservices so they can identify the user and check permissions themselves.

### 2. ðŸ—ï¸ Implementation (Spring Boot)
Use a **Feign Interceptor** or `RestTemplate` interceptor to copy the `Authorization` header from the incoming request context to the outgoing downstream request.

---

## 99. What is blue-green / canary deployment and when is it useful?

### 1. ðŸ—ï¸ Deployment Strategies Diagram
```mermaid
graph TD
    subgraph "Blue-Green (Switch)"
    Blue[v1 Production]
    Green[v2 New]
    LB[Load Balancer] -->|Switch 100%| Blue
    LB -.->|Wait| Green
    end

    subgraph "Canary (Phased)"
    V1[v1 90% Users]
    V2[v2 10% Users]
    LB2[Traffic Router] --> V1
    LB2 --> V2
    end
```

### 2. âš–ï¸ Comparison
- **Blue-Green**: Fast rollback, but requires doubling the infrastructure costs.
- **Canary**: Safer for high-traffic apps. If error rates spike in the 10% group, you stop the rollout immediately.

---

## 100. What are the biggest mistakes candidates make while answering microservices questions?

### 1. ðŸ—ï¸ High-ROI Advice
1. **Assuming Microservices are Always Better**: Forgetting to mention the complexity and cost overhead of a monolith.
2. **Hard-coding IPs**: Not explaining Service Discovery properly.
3. **Ignoring Observability**: Treating dev as production. In real life, if you can't trace it, you can't fix it.
4. **Poor Saga Knowledge**: Not knowing how to handle failed transactions in an async system.
5. **Lack of Idempotency**: Forgetting the "Double Payment" scenario in a distributed retry system.

---
[⬅️ Back to Index](../../README.md)
