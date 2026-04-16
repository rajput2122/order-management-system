# Order Management System

Machine coding question asked in **Licious SDE-3 Interview — Round 1**.

## Problem Statement

Design a concurrent order management system for inventory management with the following requirements:

- User can create orders (an order can have multiple order items)
- User can update order status
- Use concurrent data structures for the in-memory store
- Scope limited to concurrency management and create/update APIs

---

## Tech Stack

- Java 17
- Spring Boot 3.5.5
- Lombok
- In-memory store (no database)

---

## Design Decisions

### Concurrency

| Component | Choice | Why |
|-----------|--------|-----|
| Order store | `ConcurrentHashMap<String, Order>` | Thread-safe reads/writes without locking the entire map |
| Order status | `AtomicReference<OrderStatus>` | Lock-free status field — multiple threads can update safely |
| Status update | CAS loop (`compareAndSet`) | Prevents lost updates under concurrent status transitions |
| Order ID | `UUID.randomUUID()` | Thread-safe, guaranteed unique across threads |

### Status State Machine

Only valid forward transitions are allowed:

```
BOOKED ──► CONFIRMED ──► EXPIRED
   │              │
   └──────────────┴──► CANCELED
```

Invalid transitions return `409 Conflict`.

---

## Project Structure

```
src/main/java/com/example/demo/
├── DemoApplication.java
├── InMemoryStore.java              # ConcurrentHashMap-backed store
├── controller/
│   └── OrderController.java        # REST endpoints
├── dto/
│   ├── request/
│   │   ├── CreateOrderRequest.java
│   │   └── UpdateOrderStatusRequest.java
│   └── response/
│       └── ApiResponse.java        # Uniform response wrapper
├── exception/
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── model/
│   ├── Order.java
│   ├── OrderItem.java
│   ├── User.java
│   └── enums/
│       └── OrderStatus.java
└── service/
    └── OrderService.java           # Business logic + CAS update
```

---

## API Reference

### Create Order

```
POST /orders
```

**Request body:**
```json
{
  "userId": "u1",
  "items": [
    {
      "itemId": "item-001",
      "itemName": "Chicken Breast",
      "quantity": 2,
      "price": 349.0
    }
  ]
}
```

**Response — 201 Created:**
```json
{
  "data": {
    "orderId": "a3f1c2d4-...",
    "userId": "u1",
    "items": [...],
    "status": "BOOKED",
    "createdAt": "2026-04-16T15:00:00Z"
  },
  "meta": { "timestamp": "2026-04-16T15:00:00Z" }
}
```

---

### Update Order Status

```
PATCH /orders/{orderId}/status
```

**Request body:**
```json
{
  "status": "CONFIRMED"
}
```

**Response — 200 OK:**
```json
{
  "data": {
    "orderId": "a3f1c2d4-...",
    "status": "CONFIRMED",
    ...
  },
  "meta": { "timestamp": "2026-04-16T15:01:00Z" }
}
```

**Error — 409 Conflict (invalid transition):**
```json
{
  "error": {
    "code": "INVALID_TRANSITION",
    "message": "Invalid transition: EXPIRED -> CONFIRMED"
  }
}
```

---

## Running Locally

```bash
./gradlew bootRun
```

Server starts on `http://localhost:8888`
