[⬅️ Back to Index](../../README.md)

# Set 6: High-Level Design (HLD)
## Batch 65: Real-World Scenarios I (Questions 21-30)

---

## 21. How would you design a **URL shortener** like Bitly?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Shorten a long URL, Redirect users from short URL to long URL, Expiration of links, Custom aliases.
- **Non-Functional**: High availability (redirection must work), Low latency (redirection < 100ms), High scalability (billions of URLs).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Traffic**: 100M URLs created per month (~40 writes / sec). 1B redirections per month (~400 reads / sec). 
- **Storage**: 1 URL ~ 500 bytes. 6B URLs over 5 years = 3 TB storage.
- **Read/Write Ratio**: 10:1 (Read intensive).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    User --> LB[Load Balancer]
    LB --> App[Shortening Svc]
    App --> Cache[(Redis Cache)]
    App --> DB[(Metadata SQL/NoSQL DB)]
    App --> IDGen[Unique ID Generator]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Algorithm**: Base62 conversion. Convert a long ID (e.g., 200,000,001) to characters `[a-z, A-Z, 0-9]`.
- **Handling Redirection**: Client hits `bit.ly/xyz` -> App checks Redis -> If cache MISS, check DB -> Send `302 Found` (Temporary Redirect) with original URL in `Location` header. 
- **Edge cases**: **Duplicate URL shortening**. If two users shorten the same URL, should they get the same short link? (Trade-off: Storage vs. Uniqueness).
- **ID Generation**: To avoid collisions in a distributed system, use a **Range Handler** or **Snowflake ID**.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **301 vs 302**:
    - `301 (Permanent)`: Browser caches it, reduces server load but makes analytics (tracking clicks) impossible.
    - `302 (Temporary)`: Every click hits the server, allowing high-precision analytics. **Architect's choice: 302.**
- **Database**: Use **NoSQL (Cassandra/MongoDB)** for high scalability or **Postgres** if relational ACID is needed for billing/custom aliases.

---

## 22. How would you design a **notification system** for email, SMS, and push notifications?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Support multiple channels (Email, SMS, Push), High throughput, Template management, Opt-out support.
- **Non-Functional**: Reliable delivery (Priority queues), Scalability, Low latency.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Scale**: Sending 10M notifications/day.
- **Goals**: Decouple the "Trigger" from the "Sender" to avoid blocking business services.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    API[Notification API] --> MQ{Kafka Topics}
    subgraph "Workers"
    Email[Email Worker]
    SMS[SMS Worker]
    Push[Push Worker]
    end
    MQ --> Email
    MQ --> SMS
    MQ --> Push
    Email --> Prop[SMTP / SendGrid]
    SMS --> Twilio[Twilio / AWS SNS]
    Push --> FCM[Apple / Google Push]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Request Flow**: Origin Svc -> API (Validates template/user prefs) -> Sends to specific Kafka Topic -> Consumer processes -> Calls External Provider -> Receives Callback -> Updates Logs.
- **Edge cases**: **Rate Limiting**. Third-party providers (like Twilio) have limits.
- **Retry Mechanism**: Use **Dead Letter Queues (DLQ)** for failed notifications. After 3 retries, move to DLQ for manual investigation.
- **Priority**: System alerts (OTP) should have a separate queue from promotional emails.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Delivery Guarantee" vs. "Latency." High-reliability systems might need a "Store and Forward" approach.
- **Production Choice**: Use **Event-Driven Architecture.** It prevents your main backend from crashing if the Email Provider is slow or down.

---

## 23. How would you design a **file upload system** for large files?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Upload files (GBs), Large file support, Chunking, Resumable uploads.
- **Non-Functional**: Reliable storage, Performance, Cost-efficiency.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Don't load the entire 5GB file into server RAM.
- **Consistency**: The file must be fully uploaded before being visible to others.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    Client -->|1. Get Signed URL| App[Metadata Svc]
    App -->|2. URL| Client
    Client -->|3. Upload Chunk| S3[Storage: AWS S3 / Minio]
    S3 -->|4. Event Notification| Lambda[Post-Process]
    Lambda -->|5. Update Status| DB[(Metadata DB)]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Protocol**: **Presigned URLs**. The client talks to the App to get a temporary secret URL for S3, then uploads **Directly** to S3 to bypass the backend server bottleneck.
- **Implementation**: **Multipart Upload**. Split the 1GB file into 50MB chunks. If chunk 5 fails, only chunk 5 is retried.
- **Edge cases**: **Upload Timeout**. S3 handling the assembly of chunks once the final "Complete" signal is sent.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Putting a Proxy (like NGINX) in front of S3 for security vs. Direct upload for speed.
- **Architect's Strategy**: Use **Content Delivery Network (CDN)** with "Transfer Acceleration" (Edge locations) for global users uploading to a central US bucket.

---

## 24. How would you design a **payment processing system**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Process payments, Refund, Multi-currency, Integration with gateways (Stripe/PayPal), Reconciliation.
- **Non-Functional**: **Extremely High Reliability**, Transaction Integrity (ACID), Idempotency, Security (PCI-DSS).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Double Charging**: MUST NEVER happen.
- **Consistency**: High (Linearizability).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    User --> Checkout[Checkout Svc]
    Checkout --> Payment[Payment Executor]
    Payment --> Ledger[(Double-Entry Ledger DB)]
    Payment --> Gateway[Gateway Proxy Svc]
    Gateway --> Stripe[Stripe API]
    Ledger --> Recon[Reconciliation Svc]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Idempotency**: The client sends a unique `request_id`. The server saves this ID. If the client retries the same ID, the server returns the existing result without charging again.
- **Data Flow**: Save "PENDING" to Ledger -> Call Gateway -> Receive Result -> Save "SUCCESS/FAIL" to Ledger.
- **Edge cases**: **Timeout mid-process**. If the Gateway is slow, we use a **distributed lock** on the `order_id` to prevent concurrent processing.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Sync vs. Async. Authorizing the card is Sync; finishing the settlement is Async.
- **Mistake**: Not handling "Webhook" failures. Always verify the signature of callbacks from Stripe to prevent fraudulent fake-success messages.

---

## 25. How would you design an **order management system** for e-commerce?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Place order, Track order, Handle Inventory check, Integrated with checkout.
- **Non-Functional**: High availability, Scalability during sales, Data integrity.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Traffic**: 1k orders/sec (100k/sec during Black Friday).
- **Goal**: Prevent "Overselling" (selling items that are out of stock).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    Ordr[Order Svc] -->|Check| Inv[Inventory Svc]
    Inv -->|Lock| Redis[(Inventory Cache)]
    Ordr -->|Msg| Kafka{Order Events}
    Kafka --> Pymt[Payment Svc]
    Kafka --> Ship[Shipping Svc]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Orchestration vs. Choreography**: 
    - **Saga Pattern**: If Payment fails, the Saga must send a "Compensating Transaction" to Inventory to release the locked items.
- **Workflow**: Create Order -> Lock Inventory -> Start Payment -> [Async] Wait for Success -> Ship.
- **Edge cases**: **Concurrency**. 100 users buy the last 1 iPhone. Use **optimistic locking** in DB or **Redis Increment/Decrement** for lightning-fast inventory checks.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Reservation period." Holding an item in the cart locks it for others. If user doesn't pay in 10 mins, release it.
- **Architect Choice**: Use **Relational Database (SQL)** for Orders to ensure 100% ACID properties.

---

## 26. How would you design an **inventory management system**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Track stock levels, Low-stock alerts, Bulk updates from warehouses.
- **Non-Functional**: High consistency (most important!), Low latency for product pages.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Constraint**: Accuracy. "1 item left" must be 100% true.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Primary Data Store**: SQL (Postgres/MySQL) with row-level locks.
- **Cache**: Redis with a "Double-check" logic.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Read Path**: Fetch from Redis (Fast, maybe slightly stale).
- **Write Path**: 
    1. Start Transaction.
    2. `UPDATE inventory SET count = count - 1 WHERE sku = ? AND count > 0`.
    3. If rows changed == 1, success.
    4. Update Redis.
    5. Commit.
- **Edge cases**: **Flash Sales**. 1 Million requests for 10 items. Scale using **Request Batching**â€”combine 100 "dec" requests into one DB update statement.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Centralized vs. Regional inventory. High-scale apps partition inventory by warehouse location.
- **Common Mistake**: Calculating inventory "In code" (`select`, `count--`, `update`). This leads to race conditions. Always do the subtraction **Inside the SQL query.**

---

## 27. How would you design a **ride booking system** like Uber/Ola?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Driver tracking, Ride matching, Pricing (Surge), Mapping.
- **Non-Functional**: Real-time location (<1s), High availability, Scalability.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Location Updates**: 1M drivers sending coordinates every 5s = 200k updates / sec.
- **matching**: Finding a driver within 5km in < 2s.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    Drv[Driver App] -->|WebSocket| LocSvc[Location Receiver]
    LocSvc --> KV[(Redis/NoSQL: Late-Long)]
    User --> Match[Matching Engine]
    Match --> QuadTree[GeoHash / QuadTree]
    QuadTree --> Drivers[Filtered Drivers]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Geo-Indexing**: Use **GeoHash** or **Google S2 Library.** Partitioning the map into small squares. When a user requests a ride, the system only searches the "Square" they are in and the 8 adjacent squares.
- **Communication**: Use **WebSockets** for drivers for persistent connection and low latency.
- **Edge cases**: **Cascading Surges.** If 1000 drivers leave a region, the price goes up, but high prices might discourage usersâ€”dynamic pricing algorithms must run in <100ms.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Consistency of driver location vs. Server load. We can tolerate a 2-second lag in "seeing" a driver on a map.
- **Production Choice**: Use **Apache Kafka** to stream location data to both the matching engine AND the analytics engine.

---

## 28. How would you design a **food delivery system** like Swiggy/Zomato?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Search restaurants, Menu pricing, Order flow, Delivery partner tracking.
- **Non-Functional**: High search throughput, Real-time status updates.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Peak Load**: High during lunch/dinner.
- **Goal**: Minimize "Delivery Time Errors."

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Restaurant Svc**: Stores menus (Read intensive, use Redis).
- **Order Pipeline**: Order -> Payment -> Restaurant Accept -> Delivery Hub matched.
- **Push Engine**: Notifies user of status (Accepted -> cooking -> Picked up).

### 4. ðŸ”„ Data Flow & Implementation Details
- **Search**: Use **Elasticsearch** for fuzzy search (e.g., searching for "Piza" finds "Pizza").
- **Delivery Pathing**: Integration with Google Maps API to calculate Estimated Time of Arrival (ETA).
- **Edge cases**: **Restaurant Overload**. If the restaurant kitchen is full, the app must automatically stop taking orders.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Real-time" vs "Polling." Mobile apps often poll for status every 10s to save battery instead of keeping a socket open.
- **Architect Choice**: Multi-region for reliability (Cities are independent units).

---

## 29. How would you design a **chat/messaging system**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: 1-on-1 chat, Group chat, Read receipts, Online status.
- **Non-Functional**: Low latency (<100ms), High concurrency (billions of connections), Message persistence.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Concurrent Connections**: 100M users online.
- **Durability**: Messages must never be lost.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    UserA -->|Socket| GW[Gateway/Proxy]
    GW --> Svc[Chat Svc]
    Svc -->|Check Online| Status[(Redis: Online Status)]
    Svc -->|Save| DB[(Cassandra/NoSQL)]
    Svc -->|Push| UserB
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Connectivity**: **WebSocket** or **MQTT.** Maintain a persistent TCP connection between the client and a specific "Gateway Server."
- **Storage**: Use **Cassandra / HBase.** These handle massive writes (messages) and time-series data (chat history) better than SQL.
- **Notification**: If User B is offline, the Chat Service triggers a **Push Notification** via the Notification System (Batch 22).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Push vs. Pull. Servers "push" via sockets, but apps might "pull" (fetch history) on startup.
- **Architect's Strategy**: Use a **Message ID Generator** that is unique per chat channel to handle message ordering during network flickers.

---

## 30. How would you design a **real-time location tracking system**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Track assets (Trucks/Deliveries) in real-time, Speed alerts, Geofencing.
- **Non-Functional**: High availability, Data compression (to save battery/bandwidth).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Load**: Continuously incoming GPS points.
- **Efficiency**: Only send updates if the device has moved > 10 meters.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Stream Ingestion**: Kafka to handle millions of location events.
- **Processing**: Apache Flink to detect "Geofence Breaches" in real-time.
- **Output**: Real-time dashboard (WebSockets).

### 4. ðŸ”„ Data Flow & Implementation Details
- **Encoding**: Use **Protobuf** or **Avro** instead of JSON to reduce message size by 70%.
- **Storage**: **Time-series Database (InfluxDB / TimescaleDB).** This is optimized for storing `[ID, Lat, Long, Timestamp]`.
- **Edge cases**: **Network Dead Zones**. The device must store location locally (SQLite) and "Bulk Sync" when signal returns.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Sampling Rate." Reporting every 1s is accurate but drains battery. We use **Adaptive Sampling** (report more often when moving fast, less often if parked).
- **Security**: Encrypting location data at rest to protect user privacy.

---
[⬅️ Back to Index](../../README.md)
