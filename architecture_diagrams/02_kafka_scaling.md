[⬅️ Back to Index](../README.md)

# Architectural Design: Kafka Consumer Scaling & Rebalance

This diagram explains how Kafka handles horizontal scaling across a consumer group and the "Stop-the-World" rebalance event.

## Kafka Consumer Group Architecture

```mermaid
graph TD
    subgraph "Kafka Cluster"
    T[Topic: Orders]
    P0[P0]
    P1[P1]
    P2[P2]
    P3[P3]
    T --- P0
    T --- P1
    T --- P2
    T --- P3
    end

    subgraph "Consumer Group A"
    C1[Consumer 1]
    C2[Consumer 2]
    C1 --- P0
    C1 --- P1
    C2 --- P2
    C2 --- P3
    end

    NewC[New Consumer 3] -.->|Join Group| GroupCoord[Group Coordinator]
    GroupCoord -->|Trigger| Rebalance[REBALANCE EVENT]
    
    style Rebalance fill:#f96,stroke:#333
    style C1 fill:#bbf
    style C2 fill:#bbf
    style NewC fill:#bfb
```

## Key Concepts
1. **Partitions vs Consumers**: You can have a maximum of 4 active consumers in this group. If you add a 5th, it will stay idle.
2. **Rebalance**: When a consumer joins or leaves, Kafka redistributes partitions.
3. **Consumer Lag**: If $Producer\_Rate > (Consumer\_Count * Processing\_Rate)$, lag increases.
4. **Efficiency**: Use `Batch Polling` and `Sticky Assignor` to minimize the impact of rebalances.

---
[⬅️ Back to Index](../README.md)
