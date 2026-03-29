[⬅️ Back to Index](../../README.md)

# Set 9: Database (SQL, Design, Performance)
## Batch 83: SQL Fundamentals (Questions 1-10)

---

## 1. What is the difference between **DDL**, **DML**, **DCL**, and **TCL**?

### 1. ðŸ“Œ Concept
SQL commands are categorized based on their purpose (managing structure, data, permissions, or transactions).

### 2. ðŸ—ï¸ Categories & Examples
- **DDL (Data Definition Language)**: Changes schema/structure. (`CREATE`, `ALTER`, `DROP`). Auto-commits in many DBs.
- **DML (Data Manipulation Language)**: Changes the data content. (`INSERT`, `UPDATE`, `DELETE`, `SELECT`*).
- **DCL (Data Control Language)**: Changes permissions. (`GRANT`, `REVOKE`).
- **TCL (Transaction Control Language)**: Manages transactions. (`COMMIT`, `ROLLBACK`, `SAVEPOINT`).

### 3. ðŸ“‚ Practical Example
```sql
-- DDL
CREATE TABLE Users (id INT, name VARCHAR(50));
-- DML
INSERT INTO Users VALUES (1, 'Arjun');
-- TCL
COMMIT;
```

---

## 2. What is the difference between `DELETE`, `TRUNCATE`, and `DROP`?

### 1. ðŸ—ï¸ Comparison Matrix
| Feature | `DELETE` | `TRUNCATE` | `DROP` |
| :--- | :--- | :--- | :--- |
| **Type** | DML | DDL | DDL |
| **Logic** | Removes specific rows | Removes ALL rows | Removes Table entirely |
| **Speed** | Slow (Logs each row) | Fast (Logs page dealloc) | Immediate |
| **Recoverable** | Yes (Rollback possible) | No (Usually auto-commit) | No |
| **Where Clause** | Yes | No | No |

### 2. ðŸ”„ SQL Practice
**Input Table: `Items`**
| id | name |
| :--- | :--- |
| 1 | Phone |
| 2 | Laptop |

**Command: `DELETE FROM Items WHERE id = 1;`**
**Output: `Items`**
| id | name |
| :--- | :--- |
| 2 | Laptop |

---

## 3. What is the difference between `WHERE` and `HAVING`?

### 1. ðŸ“Œ Concept
- **WHERE**: Filters rows **before** grouping (applied to individual records).
- **HAVING**: Filters groups **after** `GROUP BY` (applied to aggregate results).

### 2. ðŸ”„ SQL Practice
**Input Table: `Sales`**
| dept | amount |
| :--- | :--- |
| IT | 500 |
| IT | 400 |
| HR | 100 |

**Query:**
```sql
SELECT dept, SUM(amount) FROM Sales 
WHERE amount > 200  -- Filter out the 100 record first
GROUP BY dept 
HAVING SUM(amount) > 800; -- Only keep IT (total 900)
```
**Output:**
| dept | SUM(amount) |
| :--- | :--- |
| IT | 900 |

---

## 4. What is the difference between `GROUP BY` and `ORDER BY`?

### 1. ðŸ“Œ Concept
- **GROUP BY**: Collapses multiple rows into a single summary row based on a column (usually for aggregation).
- **ORDER BY**: Sorts the resulting rows (Ascending/Descending).

### 2. ðŸ”„ SQL Practice
**Query**: `SELECT dept, COUNT(*) FROM Employees GROUP BY dept ORDER BY COUNT(*) DESC;`
(This groups by department and then sorts the departments with the most employees first).

---

## 5. What is the difference between `DISTINCT` and `GROUP BY`?

### 1. ðŸ“Œ Concept
- **DISTINCT**: Used to remove duplicates from the result set.
- **GROUP BY**: Used to perform calculations (sum, count) on categorical data.

### 2. ðŸ—ï¸ Internal Working
- If you use `GROUP BY` without an aggregate function, it behaves exactly like `DISTINCT` but is often slower because the DB engine prepares for a potential aggregation.

---

## 6. What is the difference between `INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`, and `FULL JOIN`?

### 1. ðŸ—ï¸ Comparison Table
- **Inner**: Matching rows in both tables.
- **Left**: All rows from Left + Matches from Right (Null if no match).
- **Right**: All rows from Right + Matches from Left.
- **Full**: All rows from both (Nulls where no match).

### 2. ðŸ”„ SQL Practice
**Table A (Users):** `(1, Raj), (2, Sam)`
**Table B (Orders):** `(1, Laptop)`

**Inner Join Output:** `(1, Raj, Laptop)`
**Left Join Output:** `(1, Raj, Laptop), (2, Sam, NULL)`

---

## 7. What is a **self join** and when is it useful?

### 1. ðŸ“Œ Concept
Applying a join where a table is joined with itself. Frequently used for **Hierarchical Data**.

### 2. ðŸ”„ SQL Practice
**Input Table: `Employees`**
| id | name | manager_id |
| :--- | :--- | :--- |
| 1 | CEO | NULL |
| 2 | Manager | 1 |

**Query:**
```sql
SELECT e1.name AS Emp, e2.name AS Boss 
FROM Employees e1 
JOIN Employees e2 ON e1.manager_id = e2.id;
```
**Output:**
| Emp | Boss |
| :--- | :--- |
| Manager | CEO |

---

## 8. What is a **cross join** and why is it dangerous if used incorrectly?

### 1. ðŸ“Œ Concept
Produces a **Cartesian Product**. Every row of Table A is joined with every row of Table B.

### 2. ðŸ”„ SQL Practice
Table A (3 rows) CROSS JOIN Table B (5 rows) = **15 rows**.
**Danger**: On a table with 1M rows, a cross join with another 1M table produces **1 Trillion rows**, crashing the DB instantly.

---

## 9. What is the difference between `UNION` and `UNION ALL`?

### 1. ðŸ“Œ Concept
- **UNION**: Combines results and **removes duplicates** (Requires a sorting/distinct pass).
- **UNION ALL**: Combines results and **keeps all rows** (Much faster).

### 2. ðŸ”„ SQL Practice
Output of `(1, 2) UNION (2, 3)` -> `(1, 2, 3)`
Output of `(1, 2) UNION ALL (2, 3)` -> `(1, 2, 2, 3)`

---

## 10. What is the difference between `IN`, `EXISTS`, and `JOIN`?

### 1. ðŸ“Œ Concept
- **IN**: Good for a small literal list `(1, 2, 3)`.
- **EXISTS**: Stops as soon as a match is found (Short-circuiting). Best for high-volume subqueries.
- **JOIN**: Best when you actually need columns from both tables in the output.

### 2. âš–ï¸ Performance Tip
Use **EXISTS** instead of `IN (subquery)` if the outer table is small and the inner table is large and indexed.

---
[⬅️ Back to Index](../../README.md)
