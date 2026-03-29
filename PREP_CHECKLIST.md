[⬅️ Back to Index](README.md)

# ✅ Interview Preparation Checklist

Before you head into your interview, use this checklist to ensure you are thinking like a **Senior Backend Engineer**.

---

## 🧠 System Design Checklist (Think HLD)
- [ ] **Scalability**: Can this system handle 10x more users? 100x?
- [ ] **Availability vs Consistency**: Which are we sacrificing (CAP Theorem)?
- [ ] **Single Point of Failure (SPOF)**: Did I identify and remove all SPOFs?
- [ ] **Monitoring**: How will I know if this system fails in production (Logs, Metrics, Traces)?
- [ ] **DB Choice**: SQL or NoSQL? Why? (Relational integrity vs horizontal scalability).

---

## 🔩 Code Quality Checklist (Think LLD)
- [ ] **SOLID**: Am I following the "O" (Open/Closed Principle) to avoid if-else bloat?
- [ ] **Thread Safety**: Is my class thread-safe? Have I checked for race conditions?
- [ ] **Immutability**: Am I using immutable objects where possible to avoid side effects?
- [ ] **Design Patterns**: Did I use the right pattern (e.g., Strategy for multiple payment vendors)?

---

## ⚡ Performance & Production Checklist
- [ ] **Caching**: Where can I add Redis to reduce DB load? What is the eviction policy?
- [ ] **Indexing**: Are my SQL queries hitting indexes? Do I have "N+1" problems?
- [ ] **Resilience**: What happens if the Payment Service is down? (Circuit Breaker/Retries).
- [ ] **Idempotency**: If the network fails, will a retry cause duplicate data?

---

## 🧘 Mental Model Checklist
- [ ] **Ask Clarifying Questions**: Don't jump to the solution immediately.
- [ ] **State Trade-offs**: "I chose X over Y because while Y is faster, X provides better data consistency."
- [ ] **Think Out Loud**: Let the interviewer follow your thought process.
- [ ] **Production-First Mindset**: Always consider how things work when they fail, not just when they work.

---
[⬅️ Back to Index](README.md)
