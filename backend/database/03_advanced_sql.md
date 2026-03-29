[⬅️ Back to Index](../../README.md)

# Set 9: Database (SQL, Design, Performance)
## Batch 85: Advanced SQL Concepts (Questions 21-30)

---

## 21. What is a **subquery** and what are its types?

### 1. ðŸ“Œ Concept
A subquery is a query nested inside another query (the outer query).

### 2. ðŸ—ï¸ Types
- **Single-row**: Returns 1 row (used with `=`, `>`, `<`).
- **Multi-row**: Returns multiple rows (used with `IN`, `ANY`, `ALL`).
- **Scalar**: Returns exactly one value (one row, one column).

### 3. ðŸ”„ SQL Practice
```sql
SELECT name FROM Employees 
WHERE salary > (SELECT AVG(salary) FROM Employees);
```

---

## 22. What is a **correlated subquery**?

### 1. ðŸ“Œ Concept
A subquery that depends on values from the outer query for its execution. The subquery runs **once for each row** processed by the outer query.

### 2. ðŸ—ï¸ SQL Query
```sql
-- Find employees who earn more than the average in THEIR department
SELECT name FROM Employees e1
WHERE salary > (
    SELECT AVG(salary) FROM Employees e2 
    WHERE e2.dept_id = e1.dept_id
);
```

---

## 23. What is a **CTE (Common Table Expression)**?

### 1. ðŸ“Œ Concept
A temporary result set that you can reference within a `SELECT`, `INSERT`, `UPDATE`, or `DELETE` statement using the `WITH` keyword. It makes queries more readable than nested subqueries.

### 2. ðŸ—ï¸ SQL Query
```sql
WITH DeptAvg AS (
    SELECT dept_id, AVG(salary) as avg_sal FROM Employees GROUP BY dept_id
)
SELECT e.name, e.salary 
FROM Employees e 
JOIN DeptAvg d ON e.dept_id = d.dept_id 
WHERE e.salary > d.avg_sal;
```

---

## 24. What are **window functions** in SQL?

### 1. ðŸ“Œ Concept
Functions that perform a calculation across a set of table rows that are somehow related to the current row. Unlike `GROUP BY`, rows are not collapsed; each row retains its identity.

### 2. ðŸ—ï¸ Formula
`FUNCTION() OVER (PARTITION BY col ORDER BY col)`

---

## 25. What is the difference between `ROW_NUMBER()`, `RANK()`, and `DENSE_RANK()`?

### 1. ðŸ—ï¸ Comparison Matrix
**Input Data: Salaries `(90, 80, 80, 70)`**
| Salary | `ROW_NUMBER` | `RANK` | `DENSE_RANK` |
| :--- | :--- | :--- | :--- |
| 90 | 1 | 1 | 1 |
| 80 | 2 | 2 | 2 |
| 80 | 3 | 2 | 2 |
| 70 | 4 | **4** (Skips 3) | **3** (No skip) |

### 2. ðŸ”„ Logic
- **Row Number**: Always sequential.
- **Rank**: Tied values get the same rank, and the next rank is skipped.
- **Dense Rank**: Tied values get the same rank, but no numbers are skipped.

---

## 26. How do you find the latest record per user using SQL?

### 1. ðŸ” Logic & Thought Process
Partition by `user_id` and order by `date` descending. Take the row where `ROW_NUMBER = 1`.

### 2. ðŸ—ï¸ SQL Query
```sql
WITH Latest AS (
    SELECT *, ROW_NUMBER() OVER(PARTITION BY user_id ORDER BY login_date DESC) as rn 
    FROM LoginHistory
)
SELECT * FROM Latest WHERE rn = 1;
```

---

## 27. How do you find consecutive duplicate values in a table?

### 1. ðŸ” Logic & Thought Process
Use `LEAD()` or `LAG()` to peek at the next/previous row for the same column value.

### 2. ðŸ—ï¸ SQL Query
```sql
SELECT num 
FROM (
    SELECT num, LAG(num) OVER(ORDER BY id) as prev 
    FROM Logs
) t 
WHERE num = prev;
```

---

## 28. How do you calculate running total using SQL?

### 1. ðŸ—ï¸ SQL Query
```sql
SELECT order_date, amount, 
       SUM(amount) OVER (ORDER BY order_date) as running_total
FROM Orders;
```

### 2. ðŸ”„ SQL Practice
**Input Table:** `(100), (200), (50)`
**Output Result:**
| Date | Amount | Running Total |
| :--- | :--- | :--- |
| D1 | 100 | 100 |
| D2 | 200 | 300 |
| D3 | 50 | 350 |

---

## 29. How do you fetch the first order placed by each customer?

### 1. ðŸ—ï¸ SQL Query
```sql
SELECT customer_id, order_id, order_date 
FROM (
    SELECT *, ROW_NUMBER() OVER(PARTITION BY customer_id ORDER BY order_date ASC) as rn 
    FROM Orders
) t 
WHERE rn = 1;
```

---

## 30. How do you find gaps in sequence IDs?

### 1. ðŸ” Logic & Thought Process
Check if the `next_id` (via `LEAD`) is not equal to `current_id + 1`.

### 2. ðŸ—ï¸ SQL Query
```sql
SELECT id, next_id 
FROM (
    SELECT id, LEAD(id) OVER (ORDER BY id) as next_id 
    FROM Invoices
) t 
WHERE next_id <> id + 1;
```

### 3. ðŸ”„ SQL Practice
**Input IDs**: `1, 2, 3, 5, 6`
**Output**: `id: 3, next_id: 5` (Indicates gap of 4).

---
[⬅️ Back to Index](../../README.md)
