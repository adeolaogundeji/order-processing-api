# Order Processing API

Java 21 Spring Boot microservice for managing customer orders through a simple order processing workflow:

`Order created -> validated -> stored in PostgreSQL -> processed -> status updated`

## Tech Stack

- Java 21
- Spring Boot 4.0.6
- Spring Web MVC
- Spring Data JPA
- PostgreSQL
- Jakarta Bean Validation
- Maven
- k6 for load testing

## Features

- Create, read, update, process, and delete orders
- PostgreSQL persistence through Spring Data JPA
- DTO-based request and response objects
- Input validation for customer name, product name, quantity, and price
- Global exception handling with clean JSON error responses
- Pagination on order listing to avoid returning large datasets at once
- Database indexes on order status and creation date
- k6 load test configured for 10,000 requests

## Architecture

```text
Client/Postman
  -> Controller
  -> Service
  -> Repository
  -> PostgreSQL
  -> Response
```

## Run Locally

Create the PostgreSQL database:

```sql
CREATE DATABASE order_processing_db;
```

Set Java and database environment variables in PowerShell:

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21.0.11"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_postgres_password"
```

The app uses this default database URL:

```text
jdbc:postgresql://localhost:5432/order_processing_db
```

You can override it with:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/order_processing_db"
```

Start the API:

```powershell
.\mvnw.cmd spring-boot:run
```

Run tests:

```powershell
.\mvnw.cmd test
```

## API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/orders` | Create a new order |
| GET | `/api/orders` | Get paginated orders |
| GET | `/api/orders/{id}` | Get one order by ID |
| PUT | `/api/orders/{id}` | Update an order |
| PUT | `/api/orders/{id}/process` | Mark an order as processed |
| DELETE | `/api/orders/{id}` | Delete an order |

## Sample Requests

Create an order:

```powershell
curl.exe -X POST "http://localhost:8080/api/orders" `
  -H "Content-Type: application/json" `
  -d '{ "customerName": "Adeola", "productName": "Laptop", "quantity": 2, "price": 999.99 }'
```

Get paginated orders:

```powershell
curl.exe "http://localhost:8080/api/orders?page=0&size=20&sort=createdAt,desc"
```

Process an order:

```powershell
curl.exe -X PUT "http://localhost:8080/api/orders/1/process"
```

Delete an order:

```powershell
curl.exe -X DELETE "http://localhost:8080/api/orders/1"
```

## Example Response

```json
{
  "id": 1,
  "customerName": "Adeola",
  "productName": "Laptop",
  "quantity": 2,
  "price": 999.99,
  "status": "PENDING",
  "createdAt": "2026-05-06T22:30:00Z",
  "updatedAt": "2026-05-06T22:30:00Z"
}
```

## Validation Example

Invalid request:

```json
{
  "customerName": "",
  "productName": "Laptop",
  "quantity": 0,
  "price": -5
}
```

Clean error response:

```json
{
  "timestamp": "2026-05-06T22:31:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/orders",
  "fieldErrors": [
    {
      "field": "customerName",
      "message": "Customer name is required"
    }
  ]
}
```

## Performance Improvements

This project avoids inefficient full-table responses by using pagination:

```text
GET /api/orders?page=0&size=20
```

It also returns DTOs instead of exposing JPA entities directly and creates database indexes for commonly queried fields:

- `status`
- `created_at`

## Load Testing

Install k6, start the Spring Boot app, then run:

```powershell
k6 run load-tests/orders-get-10k.js
```

The script sends 10,000 GET requests to:

```text
http://localhost:8080/api/orders?page=0&size=20
```

Record your result summary here after running k6:

```text
Total requests: 10,000
Failed requests: 0 / 10,000
Average response time: 5.71 ms
95th percentile response time: 12.19 ms
Requests per second: 465.21
```

Detailed results are saved in `load-tests/results-10k-summary.md`.

## Interview Explanation

I built a Java Spring Boot microservice API for order processing. The API lets users create, retrieve, update, process, and delete orders. I used PostgreSQL for persistent storage, Spring Data JPA for database operations, DTOs for clean API contracts, validation for reliable inputs, and global error handling for professional API responses. I also added pagination and database indexes to improve response efficiency, then prepared a k6 load test to simulate 10,000 requests.
