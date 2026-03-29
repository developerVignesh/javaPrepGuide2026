[⬅️ Back to Index](../README.md)

# Architectural Design: Redis Caching Patterns

This guide compares two primary strategies for managing data consistency between a cache and a database.

## 1. Cache-Aside (Lazy Loading)
The most common pattern for read-heavy systems.
```mermaid
sequenceDiagram
    participant App
    participant Cache[Redis]
    participant DB[Postgres]
    App->>Cache: GET key
    Cache-->>App: (MISS)
    App->>DB: SELECT * FROM data
    DB-->>App: result
    App->>Cache: SET key = result (TTL 3600)
    App-->>Client: data
```

## 2. Write-Through (Consistent)
Ensures that the cache always has the latest data, at the cost of slower writes.
```mermaid
sequenceDiagram
    participant App
    participant Cache[Redis]
    participant DB[Postgres]
    App->>Cache: UPDATE value
    Cache->>DB: UPDATE value
    DB-->>Cache: Success
    Cache-->>App: Done
```

## When to use what?
- **Cache-Aside**: Best for unpredictable read patterns. Simple to implement but allows stale data if the DB is updated directly.
- **Write-Through**: Best for critical data (e.g., wallet balance) where reads must be fast and data must be consistent.

---
[⬅️ Back to Index](../README.md)
