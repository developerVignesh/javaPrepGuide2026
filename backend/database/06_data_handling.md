[⬅️ Back to Index](../../README.md)

# Set 9: Database (SQL, Design, Performance)
## Batch 88: Real-world Data Handling (Questions 51-60)

---

## 51. How do you handle soft delete in DB design?

### 1. ðŸ“Œ Concept
Instead of physically deleting a row (`DELETE`), you mark it as "hidden" using a flag column.

### 2. ðŸ—ï¸ Implementation Details
- **Pattern A (Boolean)**: `is_deleted BOOLEAN DEFAULT FALSE`.
- **Pattern B (Timestamp)**: `deleted_at TIMESTAMP NULL`. (Better because it tells you *when* it was deleted).

### 3. ðŸ”„ SQL Practice
**Query**: `UPDATE users SET deleted_at = CURRENT_TIMESTAMP WHERE id = 101;`
**Select**: `SELECT * FROM users WHERE deleted_at IS NULL;`

---

## 52. What are the pros and cons of soft delete?

### 1. ðŸ—ï¸ Comparison Table
| Pros | Cons |
| :--- | :--- |
| **Recovery**: Data can be "Undeleted." | **Performance**: Every query needs `WHERE deleted_at IS NULL`. |
| **Audit**: You keep a history of the record. | **Uniqueness**: `UNIQUE` constraints (e.g., Email) fail if you try to re-create a deleted user. |
| **Referential Integrity**: No "Orphan" records in child tables. | **Compliance**: GDPR "Right to Erasure" often requires true physical delete. |

---

## 53. How would you implement audit columns like `created_at`, `updated_at`, `created_by`?

### 1. ðŸ—ï¸ Design Pattern
- **Database Trigger (Postgres)**:
```sql
CREATE OR REPLACE FUNCTION update_modified_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_order_modtime 
BEFORE UPDATE ON orders 
FOR EACH ROW EXECUTE PROCEDURE update_modified_column();
```
- **Application Logic**: Use `@CreatedDate` and `@LastModifiedDate` annotations in Spring Data JPA.

---

## 54. How do you handle versioning / optimistic locking in DB?

### 1. ðŸ“Œ Concept
Preventing "Lost Updates" without using heavy DB-level row locks.

### 2. ðŸ—ï¸ Implementation Details
1. Add a `version INT DEFAULT 0` column.
2. Every update increments the version.
3. SQL: `UPDATE account SET balance = 100, version = 2 WHERE id = 1 AND version = 1;`
4. If a conflict occurs, `Rows Affected` will be 0.

---

## 55. How do you model status transitions in DB tables?

### 1. ðŸ” Scenario & Requirements
Order: `PENDING` -> `PAID` -> `SHIPPED`.
**Goal**: Prevent illegal jumps (e.g., `PENDING` to `SHIPPED` without Payment).

### 2. ðŸ—ï¸ Design Pattern
- **Transition Table**: A metadata table `Valid_Transitions(current_status, next_status)`.
- **Logic**: Join against this table in your update query or validate in Service Layer.

---

## 56. How would you store historical changes for important business data?

### 1. ðŸ—ï¸ Pattern: Audit Table (Shadow Table)
Every time `Order` is updated, a copy is inserted into `Order_History`.

### 2. ðŸ—ï¸ Pattern: Temporal Tables (Postgres/SQL Server)
The DB automatically keeps "Snapshots" of rows for a specific timestamp range. 
`SELECT * FROM employee FOR SYSTEM_TIME AS OF '2025-01-01';`

---

## 57. How do you design DB tables for retryable workflows?

### 1. ðŸ—ï¸ Table Schema
- `id, task_type, payload, status (TODO/RETRY/FAILED/DONE), attempt_count, next_retry_at`.

### 2. ðŸ”„ Query
`SELECT * FROM background_tasks WHERE status IN ('TODO', 'RETRY') AND next_retry_at <= NOW() LIMIT 10;`

---

## 58. How do you handle idempotency in database design?

### 1. ðŸ—ï¸ Implementation Details
- **The unique Key**: Add a unique constraint on the `request_id` or ` idempotency_key` column.
- **Transactional Guard**: Wrap the check and the insert in a single transaction.

---

## 59. How would you store API request/response logs efficiently?

### 1. âš–ï¸ Performance Tip
**Never store logs in the Primary OLTP DB.** Use a Document DB (MongoDB/Elasticsearch) or a Time-Series DB (Clickhouse).
- If forced to use SQL: Use **JSONB** (Postgres) and keep the table un-indexed except for `request_id` to speed up inserts.

---

## 60. How do you archive old data safely in production?

### 1. ðŸ—ï¸ Strategy
1. **Partitioning**: Partition by month. After 1 year, "Detach" the partition.
2. **Move to History**: `INSERT INTO history SELECT * FROM main WHERE created_at < ...; DELETE FROM main WHERE ...;`
3. **Important**: Run archival in small batches (e.g., 1000 rows at a time) to avoid locking the production table for too long.

---
[⬅️ Back to Index](../../README.md)
