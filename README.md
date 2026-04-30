# Customer Transactions API (Spring Boot)

Implementation of the interview assignment using Spring Boot.

## What is implemented

- Persist customer transaction details to a database (`POST /api/v1/transactions`).
- Transfer funds between customer accounts (`POST /api/v1/accounts/transfer`).
- Retrieve and format account balance (`GET /api/v1/accounts/{accountNumber}/balance`).
- Basic validation for request payloads.
- JSON request/response APIs.
- Docker containerization (`Dockerfile`, `docker-compose.yml`).
- Message queue integration with RabbitMQ (publish + consume transaction events).
- Logging to file and central log aggregation target (Logstash TCP socket).
- Auth using JWT Bearer token.

## Quick start (Docker Compose)

```bash
docker compose up --build
```

App runs on `http://localhost:8080`.

## Local run (dev profile with H2)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Authentication

Generate token:

```bash
curl -X POST http://localhost:8080/api/v1/auth/token \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password"}'
```

Use token:

```bash
curl -X GET http://localhost:8080/api/v1/accounts/100001/balance \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

## Sample API calls

Create persisted transaction:

```bash
curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "sourceAccount":"100001",
    "destinationAccount":"100002",
    "amount":1200.50,
    "currency":"KES",
    "reference":"MPESA-001"
  }'
```

Transfer funds:

```bash
curl -X POST http://localhost:8080/api/v1/accounts/transfer \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "fromAccount":"100001",
    "toAccount":"100002",
    "amount":1000.00,
    "reference":"TRF-001"
  }'
```
