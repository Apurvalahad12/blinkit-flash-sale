# Blinkit Flash Sale Backend

A high-concurrency backend service built to manage flash sale inventory reservations, sale timers, and order processing without overselling.

## Tech Stack
- **Language:** Java
- **Framework:** Spring Boot
- **Database:** MySQL
- **Build Tool:** Maven

## Setup Instructions
1. Clone the repository:
   ```bash
   git clone https://github.com/Apurvalahad12/blinkit-flash-sale.git
   cd blinkit-flash-sale/blinkut-flash-sale-eclipse-project
   ```
2. Configure environment variables using `.env.example` as a reference.
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

## Test Logins / Credentials
- **Authentication:** None required for public endpoints (or use standard test user IDs in request payloads as specified in the problem statement).

## Feature Status
- [x] Flash sale item listing & stock availability
- [x] Atomic inventory reservation & checkout (prevents overselling under concurrent load)
- [x] Order confirmation & status tracking
- [ ] Redis distributed caching (planned improvement)

## API Endpoints
*(Note: Keep endpoint paths identical to your controller routes and problem statement)*
- `GET /api/flash-sale/items` – Retrieve active flash sale items and remaining stock
- `POST /api/flash-sale/reserve` – Reserve or purchase an item during the flash sale window

## AI Usage Log
- Used AI assistance to structure documentation (`README.md`, `ARCHITECTURE.md`) and review concurrency handling patterns. All core application logic, database integration, and endpoints were implemented and verified locally.
