[⬅️ Back to Index](../../README.md)

# Set 9: Database (SQL, Design, Performance)
## Batch 87: Use-case Based Queries (Questions 41-50)

---

## 41. How would you fetch the latest order status for each order?

### 1. ðŸ” Logic & Thought Process
Order status is stored in a `history` table. We need the record with the maximum `updated_at` for each `order_id`.

### 2. ðŸ—ï¸ SQL Query
```sql
SELECT order_id, status 
FROM (
    SELECT order_id, status, 
           ROW_NUMBER() OVER(PARTITION BY order_id ORDER BY updated_at DESC) as rn 
    FROM order_status_history
) t 
WHERE rn = 1;
```

---

## 42. How would you find users who logged in from multiple devices in the last 7 days?

### 1. ðŸ—ï¸ SQL Query
```sql
SELECT user_id, COUNT(DISTINCT device_id) as device_count
FROM login_history
WHERE login_time >= CURRENT_DATE - INTERVAL '7 days'
GROUP BY user_id
HAVING COUNT(DISTINCT device_id) > 1;
```

---

## 43. How would you identify inactive users who have not logged in for 90 days?

### 1. ðŸ—ï¸ SQL Query
```sql
SELECT user_id, name 
FROM users 
WHERE last_login < CURRENT_DATE - INTERVAL '90 days'
OR last_login IS NULL;
```

---

## 44. How would you find products that are low in stock?

### 1. ðŸ” Logic & Thought Process
Assume we have a `threshold` column. If `stock < threshold`, it is low.

### 2. ðŸ—ï¸ SQL Query
```sql
SELECT product_id, product_name, stock_level 
FROM inventory 
WHERE stock_level <= low_stock_threshold;
```

---

## 45. How would you fetch failed payments that need retry?

### 1. ðŸ” Logic & Thought Process
Status must be `FAILED`. We might only want to retry if the failure was `TRANSIENT` and it hasn't exceeded 3 attempts.

### 2. ðŸ—ï¸ SQL Query
```sql
SELECT * FROM payments 
WHERE status = 'FAILED' 
AND retry_count < 3 
AND error_type = 'TRANSIENT';
```

---

## 46. How would you find users who used the same coupon multiple times illegally?

### 1. ðŸ” Logic & Thought Process
A coupon has a `per_user_limit`. If usage records for a user/coupon pair exceed this, it's a violation.

### 2. ðŸ—ï¸ SQL Query
```sql
SELECT user_id, coupon_code, COUNT(*) as usage_count
FROM coupon_usage
GROUP BY user_id, coupon_code
HAVING COUNT(*) > (SELECT per_user_limit FROM coupons WHERE code = coupon_code);
```

---

## 47. How would you detect duplicate transactions in a payment table?

### 1. ðŸ” Logic & Thought Process
Define duplicate: Same `user_id`, same `amount`, and same `merchant_id` within a 5-minute window.

### 2. ðŸ—ï¸ SQL Query
```sql
SELECT p1.id, p2.id, p1.user_id, p1.amount 
FROM payments p1 
JOIN payments p2 ON p1.user_id = p2.user_id 
    AND p1.amount = p2.amount 
    AND p1.id <> p2.id 
    AND p1.created_at BETWEEN p2.created_at - INTERVAL '5 minutes' AND p2.created_at + INTERVAL '5 minutes';
```

---

## 48. How would you identify suspicious repeated login failures?

### 1. ðŸ—ï¸ SQL Query (Window Function Approach)
```sql
SELECT user_id, ip_address 
FROM (
    SELECT user_id, ip_address, 
           COUNT(*) OVER(PARTITION BY ip_address ORDER BY login_time RANGE BETWEEN INTERVAL '10 minutes' PRECEDING AND CURRENT ROW) as fail_count 
    FROM login_history 
    WHERE login_status = 'FAILED'
) t 
WHERE fail_count > 5;
```

---

## 49. How would you fetch all pending jobs older than 15 minutes?

### 1. ðŸ—ï¸ SQL Query
```sql
SELECT job_id, type 
FROM background_jobs 
WHERE status = 'PENDING' 
AND created_at < CURRENT_TIMESTAMP - INTERVAL '15 minutes';
```

---

## 50. How would you fetch all records created today but not updated since then?

### 1. ðŸ—ï¸ SQL Query
```sql
SELECT * FROM orders 
WHERE created_at >= CURRENT_DATE 
AND updated_at = created_at;
```

### ðŸ”„ SQL Practice
**Input Table: `Orders`**
| id | created_at | updated_at |
| :--- | :--- | :--- |
| 1 | 2026-03-29 08:00 | 2026-03-29 08:00 | -- MATCH
| 2 | 2026-03-29 08:00 | 2026-03-29 09:00 | -- CHANGED
| 3 | 2026-03-28 | 2026-03-28 | -- OLD

**Output Result:**
| id |
| :--- |
| 1 |

---
[⬅️ Back to Index](../../README.md)
