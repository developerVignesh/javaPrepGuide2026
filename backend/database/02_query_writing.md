[⬅️ Back to Index](../../README.md)

# Set 9: Database (SQL, Design, Performance)
## Batch 84: Query Writing & Logic (Questions 11-20)

---

## 11. Write a query to find the **second highest salary** from an employee table.

### 1. ðŸ” Logic & Thought Process
1. Sort salaries in descending order.
2. Filter out the absolute highest.
3. Take the top of the remaining.
4. (Or use `OFFSET` if your DB supports it).

### 2. ðŸ—ï¸ SQL Query
```sql
SELECT MAX(Salary) FROM Employee 
WHERE Salary < (SELECT MAX(Salary) FROM Employee);
```

### 3. ðŸ”„ SQL Practice
**Input Table: `Employee`**
| id | name | Salary |
| :--- | :--- | :--- |
| 1 | Alice | 5000 |
| 2 | Bob | 7000 |
| 3 | Charlie | 6000 |

**Output Result:**
| MAX(Salary) |
| :--- |
| 6000 |

---

## 12. Write a query to find **duplicate records** in a table.

### 1. ðŸ” Logic & Thought Process
1. Group by the columns that define a "duplicate" (e.g., email).
2. Use `HAVING` to find groups where the `COUNT` is greater than 1.

### 2. ðŸ—ï¸ SQL Query
```sql
SELECT email, COUNT(*) 
FROM Users 
GROUP BY email 
HAVING COUNT(*) > 1;
```

### 3. ðŸ”„ SQL Practice
**Input Table: `Users`**
| id | email |
| :--- | :--- |
| 1 | a@b.com |
| 2 | c@d.com |
| 3 | a@b.com |

**Output Result:**
| email | COUNT(*) |
| :--- | :--- |
| a@b.com | 2 |

---

## 13. Write a query to delete duplicate rows while keeping one.

### 1. ðŸ” Logic & Thought Process
1. Identify all rows that have duplicates.
2. Keep the row with the `MIN` ID (or `MAX` ID).
3. Delete everything else.

### 2. ðŸ—ï¸ SQL Query
```sql
DELETE FROM Users 
WHERE id NOT IN (
    SELECT MIN(id) 
    FROM Users 
    GROUP BY email
);
```

### 3. âš–ï¸ Performance Tip
In Postgres/SQL Server, using a **Common Table Expression (CTE)** with `ROW_NUMBER()` is much faster for large tables.

---

## 14. Write a query to get the **nth highest salary**.

### 1. ðŸ” Logic & Thought Process
Use `OFFSET`. To get the Nth highest, skip `N-1` rows and take 1.

### 2. ðŸ—ï¸ SQL Query (MySQL/Postgres)
```sql
SELECT DISTINCT Salary 
FROM Employee 
ORDER BY Salary DESC 
LIMIT 1 OFFSET (N-1);
```

### 3. ðŸ”„ SQL Practice (N=3)
**Input Table: `Employee`**
| Salary |
| :--- |
| 9000 |
| 8000 |
| 7000 |
| 6000 |

**Output Result:**
| Salary |
| :--- |
| 7000 |

---

## 15. Write a query to find employees who joined in the **last 30 days**.

### 1. ðŸ” Logic & Thought Process
Compare the `joined_date` against the current system date minus an interval.

### 2. ðŸ—ï¸ SQL Query (SQL Server / MySQL)
```sql
-- MySQL
SELECT * FROM Employees 
WHERE join_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY);
```

### 3. ðŸ”„ SQL Practice (Today: 2026-03-29)
**Input Table:** `(1, 2026-03-20), (2, 2026-01-01)`
**Output:** Row 1 (Joined 9 days ago).

---

## 16. Write a query to count how many employees are in each department.

### 1. ðŸ—ï¸ SQL Query
```sql
SELECT dept_name, COUNT(emp_id) 
FROM Departments d
LEFT JOIN Employees e ON d.id = e.dept_id
GROUP BY dept_name;
```

### 2. ðŸ”„ SQL Practice
**Input Result:**
| dept_name | Count |
| :--- | :--- |
| IT | 150 |
| HR | 12 |

---

## 17. Write a query to fetch departments having more than 5 employees.

### 1. ðŸ—ï¸ SQL Query
```sql
SELECT dept_id 
FROM Employees 
GROUP BY dept_id 
HAVING COUNT(*) > 5;
```

---

## 18. Write a query to get customers who placed **more than 3 orders**.

### 1. ðŸ—ï¸ SQL Query
```sql
SELECT customer_id, COUNT(order_id) as total_orders
FROM Orders
GROUP BY customer_id
HAVING COUNT(order_id) > 3;
```

### 2. ðŸ”„ SQL Practice
**Input Table: `Orders`**
| customer_id | order_id |
| :--- | :--- |
| 101 | 1 |
| 101 | 2 |
| 101 | 3 |
| 101 | 4 |
| 102 | 5 |

**Output Result:**
| customer_id | total_orders |
| :--- | :--- |
| 101 | 4 |

---

## 19. Write a query to fetch top 5 highest paid employees.

### 1. ðŸ—ï¸ SQL Query
```sql
SELECT name, Salary 
FROM Employee 
ORDER BY Salary DESC 
LIMIT 5;
```

---

## 20. Write a query to get all customers who never placed an order.

### 1. ðŸ” Logic & Thought Process
Find all IDs in the `Customers` table that do **not** exist in the `Orders` table.

### 2. ðŸ—ï¸ SQL Query
```sql
SELECT name 
FROM Customers c
LEFT JOIN Orders o ON c.id = o.customer_id
WHERE o.customer_id IS NULL;
```

### 3. âš–ï¸ Performance Tip
Using `NOT EXISTS` is often faster than a `LEFT JOIN` for this specific "anti-pattern" query, as the DB can stop searching as soon as it finds one match.

---
[⬅️ Back to Index](../../README.md)
