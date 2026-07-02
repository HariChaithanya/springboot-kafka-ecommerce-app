# Spring Boot Kafka E-Commerce Microservices

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-7.6-black.svg)](https://kafka.apache.org/)
[![Maven](https://img.shields.io/badge/Maven-Multi--module-blue.svg)](https://maven.apache.org/)

A real-world style event-driven e-commerce application built with **Spring Boot** microservices and **Apache Kafka**.  
Place an order via REST API, validate inventory asynchronously, and send customer notifications — all decoupled through Kafka topics.

## Table of Contents

- [About](#about)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Services](#services)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [API Usage](#api-usage)
- [Kafka Topics](#kafka-topics)
- [Sample Products](#sample-products)
- [Project Structure](#project-structure)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)
- [License](#license)

## About

This repository demonstrates a common production pattern for microservices communication:

1. **Order Service** accepts HTTP requests and publishes order events.
2. **Stock Service** consumes orders, checks inventory, persists data, and publishes the result.
3. **Email Service** consumes finalized order events and sends notifications.

Each service runs independently, scales separately, and communicates only through Kafka — no direct service-to-service HTTP calls.

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.4 |
| Messaging | Apache Kafka (Spring Kafka) |
| Database | H2 (stock-service) |
| Build | Maven (multi-module) |
| Infrastructure | Docker Compose (Kafka, Zookeeper, Kafka UI) |

## Architecture

```mermaid
flowchart LR
    Client -->|POST /api/v1/orders| OrderService
    OrderService -->|PENDING| OrderTopic[(order_topics)]
    OrderTopic --> StockService
    StockService -->|CONFIRMED / REJECTED| NotificationTopic[(order_notification_topics)]
    NotificationTopic --> EmailService
    StockService --> H2[(H2 Database)]
```

**Event flow**

1. Client places an order → `order-service` publishes `PENDING` to `order_topics`
2. `stock-service` validates stock, updates inventory, saves the order
3. `stock-service` publishes `CONFIRMED` or `REJECTED` to `order_notification_topics`
4. `email-service` consumes the notification and logs the email (simulated)

## Services

| Service | Port | Description |
|---------|------|-------------|
| `order-service` | 8082 | REST API + Kafka producer |
| `stock-service` | 8083 | Inventory management + Kafka consumer/producer |
| `email-service` | 8081 | Order notification consumer |
| Kafka UI | 8090 | Web UI to inspect topics and messages |

## Prerequisites

- [Java 17+](https://adoptium.net/)
- [Maven 3.9+](https://maven.apache.org/download.cgi)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (for Kafka)

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/springboot-kafka-ecommerce-app.git
cd springboot-kafka-ecommerce-app
```

### 2. Start Kafka infrastructure

```bash
docker compose up -d
```

| Component | URL |
|-----------|-----|
| Kafka broker | `localhost:9092` |
| Kafka UI | http://localhost:8090 |

### 3. Build all modules

From the project root:

```bash
mvn clean install
```

### 4. Run the microservices

Open three terminals and start each service:

```bash
# Terminal 1
cd order-service/order-service
mvn spring-boot:run

# Terminal 2
cd stock-service/stock-service
mvn spring-boot:run

# Terminal 3
cd email-service/email-service
mvn spring-boot:run
```

> **Windows (PowerShell):** Use `;` instead of `&&` if chaining commands in one line.

### 5. Verify everything is running

- Order API: http://localhost:8082
- Stock H2 console: http://localhost:8083/h2-console
- Email service: http://localhost:8081
- Kafka UI: http://localhost:8090

## API Usage

### Place an order (success)

**Linux / macOS / Git Bash**

```bash
curl -X POST http://localhost:8082/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "P001",
    "name": "iPhone 15",
    "quantity": 2,
    "price": 999.99,
    "customerEmail": "customer@example.com"
  }'
```

**Windows PowerShell**

```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8082/api/v1/orders" `
  -ContentType "application/json" `
  -Body '{"productId":"P001","name":"iPhone 15","quantity":2,"price":999.99,"customerEmail":"customer@example.com"}'
```

**Example response (`201 Created`)**

```json
{
  "message": "Order received and pending stock validation",
  "status": "PENDING",
  "order": {
    "orderId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "productId": "P001",
    "name": "iPhone 15",
    "quantity": 2,
    "price": 999.99,
    "customerEmail": "customer@example.com"
  }
}
```

### Test order rejection (insufficient stock)

```bash
curl -X POST http://localhost:8082/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "P001",
    "name": "iPhone 15",
    "quantity": 999,
    "price": 999.99,
    "customerEmail": "customer@example.com"
  }'
```

Check the `stock-service` and `email-service` logs to see the rejection flow.

## Kafka Topics

| Topic | Producer | Consumer | Purpose |
|-------|----------|----------|---------|
| `order_topics` | order-service | stock-service | New order events |
| `order_notification_topics` | stock-service | email-service | Confirmed or rejected orders |

## Sample Products

Pre-seeded in `stock-service` on startup:

| Product ID | Name | Stock | Price |
|------------|------|-------|-------|
| P001 | iPhone 15 | 50 | $999.99 |
| P002 | MacBook Pro | 25 | $1999.99 |
| P003 | AirPods Pro | 100 | $249.99 |

### H2 Console (stock-service)

| Setting | Value |
|---------|-------|
| URL | http://localhost:8083/h2-console |
| JDBC URL | `jdbc:h2:mem:stockdb` |
| Username | `sa` |
| Password | *(empty)* |

## Project Structure

```
springboot-kafka-ecommerce-app/
├── base-domains/
│   └── base-domains/              # Shared DTOs (Order, OrderEvent, OrderStatus)
├── order-service/
│   └── order-service/             # REST API + Kafka producer
├── stock-service/
│   └── stock-service/             # Inventory + Kafka consumer/producer + H2
├── email-service/
│   └── email-service/             # Notification consumer
├── docker-compose.yml             # Kafka, Zookeeper, Kafka UI
├── pom.xml                        # Parent Maven POM
└── README.md
```

## Troubleshooting

| Issue | Solution |
|-------|----------|
| `Connection refused` on port 9092 | Ensure Docker Desktop is running, then run `docker compose up -d` |
| `package com.chaithu.basedomains.dto does not exist` | Run `mvn clean install` from the project root first |
| Services start but no messages flow | Confirm all three services are running and topics exist in Kafka UI |
| Port already in use | Stop the conflicting process or change `server.port` in `application.properties` |

**Useful commands**

```bash
# Check running containers
docker compose ps

# View Kafka logs
docker compose logs -f kafka

# Stop infrastructure
docker compose down
```

## Contributing

Contributions are welcome! To contribute:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/my-feature`)
3. Commit your changes (`git commit -m "Add my feature"`)
4. Push to the branch (`git push origin feature/my-feature`)
5. Open a Pull Request

Please keep changes focused and include a clear description in your PR.

## License

This project is open source. Add your preferred license file (e.g. `LICENSE`) before publishing.
