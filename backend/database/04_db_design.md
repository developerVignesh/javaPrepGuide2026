[⬅️ Back to Index](../../README.md)

# Set 9: Database (SQL, Design, Performance)
## Batch 86: DB Design / Schema (Questions 31-40)

---

## 31. How would you design a table for **user login history**?

### 1. ðŸ” Requirements Analysis
- Track each login event.
- Track device info, IP, and status (Success/Fail).
- **Scale**: Millions of logins per month.

### 2. ðŸ—ï¸ Table Schema (DDL)
```sql
CREATE TABLE login_history (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    user_id BIGINT NOT NULL,
    login_time TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    ip_address INET,
    device_info TEXT,
    login_status VARCHAR(10) CHECK (login_status IN ('SUCCESS', 'FAILED')),
    failure_reason TEXT
);
```

### 3. ðŸ”„ Sample Data
**Input:** `user_id: 101, status: SUCCESS, IP: 1.1.1.1`
**Output Result:**
| id | user_id | login_time | status |
| :--- | :--- | :--- | :--- |
| 1 | 101 | 2026-03-29 10:00:00 | SUCCESS |

### 4. âš–ï¸ Indexing Strategy
- **Index on `user_id`**: For "Show me my login history."
- **Index on `login_time`**: For "Logins today."
- **Partitioning**: Partition by `RANGE (login_time)` monthly if data grows to billions.

---

## 32. How would you design a table for **order management system**?

### 1. ðŸ” Table Design
1. **Orders (Master)**: `id, user_id, status, total_amount, created_at`.
2. **Order_Items (Details)**: `id, order_id, product_id, quantity, price_at_purchase`.

### 2. ðŸ—ï¸ DDL (Simplified)
```sql
CREATE TABLE orders (
    id UUID PRIMARY KEY,
    user_id UUID,
    status VARCHAR(20),
    total DECIMAL(10,2),
    created_at TIMESTAMP
);
```

### 3. âš–ï¸ Senior Tip
**Never join on `product_name`.** If the price or name changes tomorrow, the history is corrupted. Always store the **Price at Purchase** inside the `order_items` table.

---

## 33. How would you design a table for **inventory tracking**?

### 1. ðŸ” Requirements Analysis
- Current stock levels.
- Track movements (In/Out).
- Prevent race conditions (Double deduction).

### 2. ðŸ—ï¸ Table Schema
- **Stock**: `product_id (PK), quantity_available, version`.
- **Stock_Log**: `id, product_id, change_amount, reason (SALE/RETURN/RESTOCK), timestamp`.

### 3. ðŸ”„ Logic
Use **Optimistic Locking** (`version` column) or `UPDATE ... SET q = q - 1 WHERE id = 1 AND q > 0`.

---

## 34. How would you design a schema for **payment transactions**?

### 1. ðŸ—ï¸ Table Schema (DDL)
```sql
CREATE TABLE payments (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    transaction_ref VARCHAR(100) UNIQUE, -- From Provider (Stripe/PayPal)
    amount DECIMAL(15,2),
    currency CHAR(3),
    status VARCHAR(20), -- PENDING, COMPLETED, FAILED, REFUNDED
    gateway_response JSONB -- Store full provider detail
);
```

### 2. âš–ï¸ Senior Tip
Use `DECIMAL` or `BIGINT` (cents) for money. **NEVER use FLOAT/DOUBLE** due to precision errors $0.1 + 0.2 \neq 0.3$.

---

## 35. How would you design a table for **audit logs**?

### 1. ðŸ” Concept
Tracking "Who changed What and When."

### 2. ðŸ—ï¸ Table Schema
```sql
CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY,
    table_name VARCHAR(50),
    record_id VARCHAR(50),
    action VARCHAR(10), -- INSERT/UPDATE/DELETE
    old_value JSONB,
    new_value JSONB,
    changed_by BIGINT,
    changed_at TIMESTAMP
);
```

---

## 36. How would you design a table for **notification history**?

### 1. ðŸ—ï¸ Table Design
- `id, user_id, type (SMS/EMAIL/PUSH), content, status (SENT/FAILED/READ), updated_at`.

### 2. ðŸ”„ Sample Scenario
**Query**: "Count unread notifications for User X."
**Indexing**: Index on `(user_id, status)` where `status = 'UNREAD'`. (Partial Index).

---

## 37. How would you design a DB schema for **coupon usage tracking**?

### 1. ðŸ—ï¸ Table Design
1. **Coupons**: `code (PK), discount_type, value, start_date, expiry_date, total_limit, per_user_limit`.
2. **Coupon_Usage**: `id, coupon_code, user_id, order_id, applied_at`.

### 2. ðŸ”„ Usage Logic
**Constraint**: Before applying, `SELECT COUNT(*) FROM Coupon_Usage WHERE user_id = ? AND coupon_code = ?`.

---

## 38. How would you design a schema for **wallet / reward points**?

### 1. ðŸ—ï¸ Table Design
1. **Wallet**: `user_id, balance, last_updated`.
2. **Wallet_Transactions**: `id, user_id, amount, type (CREDIT/DEBIT), description, created_at`.

### 2. âš–ï¸ Senior Tip
**Balance is Derived.** For high-integrity systems, the `balance` is just a cache. The source of truth is the **Sum of Transactions**.

---

## 39. How would you design a schema for **seat booking / ticket booking**?

### 1. ðŸ—ï¸ Table Design
1. **Shows**: `id, movie_id, cinema_id, start_time`.
2. **Seats**: `id, show_id, seat_number, status (AVAILABLE/LOCKED/BOOKED), user_id`.

### 2. ðŸ”„ Logic
Use a **Composite Unique Index** on `(show_id, seat_number)` to prevent data corruption at the DB level.

---

## 40. How would you design a schema for **document versioning**?

### 1. ðŸ—ï¸ Table Design
```sql
CREATE TABLE document_versions (
    doc_id UUID,
    version_num INT,
    content TEXT,
    updated_by UUID,
    PRIMARY KEY (doc_id, version_num)
);
```

### 2. ðŸ”„ Sample Query
**Query**: "Get latest version of Doc 101."
`SELECT * FROM document_versions WHERE doc_id = '101' ORDER BY version_num DESC LIMIT 1;`

---
[⬅️ Back to Index](../../README.md)
