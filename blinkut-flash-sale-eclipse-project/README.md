# Blinkut Flash Sale Backend (Java 17 / Spring Boot 3)

This Eclipse-importable Maven project provides a runnable backend foundation and preserves the required evaluation API paths.

## Import into Eclipse
1. Extract the ZIP.
2. Eclipse → File → Import → Maven → Existing Maven Projects.
3. Select this folder and finish.
4. Run `com.blinkut.FlashSaleApplication` as a Spring Boot App (or run `mvn spring-boot:run`).

Java 17 and Maven are required. By default it starts with an in-memory H2 database.

## Run with PostgreSQL
`docker compose up --build`

## API contracts
- `GET /api/stores/{storeId}/products`
- `POST /api/cart/reserve` JSON: `{"store_id":"store-1","product_id":"p-1","qty":1}`
- `POST /api/checkout` JSON: `{"reservation_id":"..."}` and header `Idempotency-Key: unique-key`
- `GET /api/orders/{id}`
- `POST /api/payments/webhook` signed with `X-Signature: t=<unix>,v1=<hex>`
- `POST /api/eval/setup` JSON: `{"store_id":"store-1","product_id":"p-1","stock":100,"users":10}`

Set `EVAL_ENABLED=true` to enable setup. Default webhook secret is the brief's test secret; set `PAYMENT_WEBHOOK_SECRET` in deployment.

## Important implementation notes
- Inventory reservation uses one conditional SQL UPDATE (`available >= qty`) so concurrent reservations cannot drive available stock below zero.
- Reservations expire after 120 seconds and are released by a scheduled expiry job.
- Checkout is idempotent by `Idempotency-Key`.
- Outbox records are persisted in the same transaction as domain changes.
- Payment webhook uses HMAC-SHA256 and a 5-minute timestamp tolerance.
- Actuator health and metrics are exposed under `/actuator`.

## Event schemas (JSON)
All events carry an event type, aggregate key and payload. `aggregate_key` is the product ID for inventory events and order ID for order events.

`InventoryReserved`: `{"reservation_id":"string","store_id":"string","product_id":"string","qty":1}`
`InventoryConfirmed`: `{"reservation_id":"string","product_id":"string"}`
`InventoryReleased`: `{"reservation_id":"string","product_id":"string"}`
`PaymentRequested`: `{"order_id":"string","reservation_id":"string"}`
`OrderConfirmed`: `{"order_id":"string"}`
`OrderFailed`: `{"order_id":"string"}`

## k6 smoke/load script
Run: `k6 run load/k6.js`
Set `BASE_URL` and `STORE_ID`, `PRODUCT_ID`. Seed the test stock first.

## Scope / honest status
This is a runnable MVP scaffold, not a fully completed production-grade implementation of every scored item. Before submission, wire the outbox publisher to RabbitMQ/Kafka, implement a CQRS read projection and cache invalidation, add real client/service authentication, rate limiting/waiting-room backpressure, a notification consumer, DLQ/replay, distributed correlation/RED dashboard, and run/rehearse load tests against the deployed URL. Do not claim M4–M7 are fully satisfied until these are implemented and evidenced.
