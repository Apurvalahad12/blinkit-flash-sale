# System Architecture – Blinkit Flash Sale Backend

## High-Level System Flow

[Client / Evaluator]
        │
        ▼ (HTTP REST Requests)
[Spring Boot Controller Layer]
        │
        ▼ (Transactional Business Logic)
[Service Layer – Atomic Stock Locking]
        │
        ▼ (JDBC / JPA)
[MySQL Database]

## Data Model
- **Product / FlashSaleItem**: `id`, `name`, `total_stock`, `available_stock`, `price`, `sale_start_time`, `sale_end_time`, `version`
- **Order / Reservation**: `id`, `user_id`, `product_id`, `quantity`, `status`, `created_at`

## Key Engineering Trade-Offs
- **Concurrency Control (Database Locking vs. In-Memory):** Used database-level transactional locking (pessimistic/optimistic locking in MySQL) rather than simple in-memory counters so inventory remains strictly consistent across concurrent requests and never oversells.
- **Latency vs. Consistency:** Prioritized strict ACID consistency in MySQL over eventual consistency to guarantee accurate stock counts during peak flash-sale bursts, trading slightly higher write latency for zero race conditions.
