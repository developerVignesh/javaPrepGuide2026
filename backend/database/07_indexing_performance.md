[⬅️ Back to Index](../../README.md)

# Set 9: Database (SQL, Design, Performance)
## Batch 89: Indexing & Query Optimization (Questions 61-75)

---

## 61. What is an index in a database?

### 1. ðŸ“Œ Concept
An index is a disk-based data structure (usually a B-Tree) that helps the database find specific rows faster without scanning the entire table.

### 2. ðŸ—ï¸ High-Level Diagram
```mermaid
graph LR
    User[Query: id=500] --> Index{B-Tree Index}
    Index -->|Pointer| Row[Row 500 on Disk]
```

### 3. ðŸ” Importance
Without an index, finding 1 row in 1,000,000 takes O(N) time. With an index, it takes O(log N) time (~20 operations).

---

## 63. What is the difference between **clustered** and **non-clustered** index?

### 1. ðŸ—ï¸ Comparison Table
| Feature | **Clustered Index** | **Non-Clustered Index** |
| :--- | :--- | :--- |
| **Logic** | Data *is* the index (Sorted on disk). | Index points to the data (Separate file). |
| **Limit** | Only 1 per table. | Multiple (e.g., 255) per table. |
| **Speed** | Faster (No lookup step). | Slightly slower (Needs a lookup). |
| **Example** | Primary Key. | Secondary fields like Email. |

---

## 64. What is a **composite index**?

### 1. ðŸ“Œ Concept
An index built on multiple columns (e.g., `(user_id, status)`).

### 2. ðŸ—ï¸ The "Full Power" Logic
- It works for queries that use:
    - Both columns: `WHERE user_id = ? AND status = ?`
    - The first column: `WHERE user_id = ?`
- **Does NOT work** for the second column alone: `WHERE status = ?`.

---

## 65. How do you decide the order of columns in a composite index?

### 1. âš–ï¸ Senior Rule: Selectivity First
Place the most "Selective" column (the one that filters out the most rows) first.
**Example**: `(last_name, gender)` is better than `(gender, last_name)` because Gender only halves the rows, while Last Name might filter 99%.

---

## 68. Why might a query still be slow even if an index exists?

### 1. ðŸ—ï¸ Diagnostic Flow (HLD)
1. **Low Selectivity**: The index returns 50% of the table; the DB chooses a full scan instead.
2. **Stale Stats**: The DB engine thinks the table is small and ignores the index.
3. **Implicit Conversion**: `WHERE phone_num = 123` (Int) when column is `VARCHAR` (String). The index is ignored for casting.
4. **Range Gaps**: You have a composite index on `(A, B, C)` but the query filters on `(A, C)`.

---

## 69. What is an **index scan** vs **index seek**?

### 1. ðŸ“Œ Concept
- **Index Seek**: The DB jumps directly to the correct page (Direct pinpoint). **FAST.**
- **Index Scan**: The DB reads every page of the *index file* itself. (Better than table scan, but still slow). **SLOW.**

---

## 70. What is a **covering index**?

### 1. ðŸ“Œ Concept
An index that contains all the columns requested by a `SELECT` query.

### 2. ðŸ—ï¸ Logic Flow
- If query is: `SELECT name FROM Users WHERE id = 101`.
- And index is on: `(id, name)`.
- The DB reads the index and **never touches the main table data**, saving a massive amount of I/O.

---

## 72. Why is using functions on indexed columns often bad for performance?

### 1. ðŸ—ï¸ Antipattern
**Query**: `SELECT * FROM users WHERE UPPER(email) = 'ADMIN@ABC.COM';`
**Result**: The index on `email` is **INVALIDATED** because the DB has to calculate `UPPER()` for every single row to check the match. This is called "Non-SARGable."

---

## 73. Why is `SELECT *` bad in production queries?

### 1. âš–ï¸ Senior Decision
1. **I/O waste**: You fetch `text` or `blob` columns you don't need.
2. **Breaks Covering Index**: You force the DB to go to the data pages instead of the index pages.
3. **Application Memory**: You bloat your Java/Spring Boot objects with useless data.

---

## 75. Why can `LIKE '%abc%'` be slow?

### 1. ðŸ“Œ Logic
Indexes use B-Trees, which sort from **Left to Right**. 
- `LIKE 'abc%'` can use the index (Seek).
- `LIKE '%abc%'` (Leading wildcard) forces a **Full Table Scan** because the DB doesn't know where to start looking in the sorted tree.

---
[⬅️ Back to Index](../../README.md)
