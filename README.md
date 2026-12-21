
# RetailOps – Order Service

## Overview

Retail Order Service is a reactive microservice responsible for managing customers, products, orders and order items within the RetailOps enterprise platform.

The service provides REST APIs consumed by the ecommerce website, Retail Shipment Service, Retail Auth Service and Agentic AI Customer Support application.

It is designed using reactive programming principles to support asynchronous and non-blocking application development.

## Key Features

- Customer profile management
- Product catalog management and retrieval
- Atomic order creation
- Order and order-item retrieval
- Customer-specific order history
- Order status management
- Optimistic locking
- Server-side order amount calculation
- JWT authentication
- Customer-level resource authorization
- Reactive PostgreSQL connectivity
- Swagger API documentation

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 21 |
| Application Framework | Spring Boot |
| Reactive Framework | Spring WebFlux |
| Database Connectivity | Spring Data R2DBC |
| Database | PostgreSQL |
| Security | Spring Security |
| Authentication | JWT, RS256 |
| API Documentation | OpenAPI, Swagger |
| Build Tool | Maven |

## System Architecture

```mermaid
flowchart TD
    UI["Ecommerce Website"]
    AI["Agentic AI Customer Support"]
    AUTH["Retail Auth Service"]
    SHIPMENT["Retail Shipment Service"]

    UI --> ORDER["Retail Order Service"]
    AI --> ORDER
    AUTH -->|Create Customer Profile| ORDER
    SHIPMENT -->|Order Verification| ORDER

    ORDER --> CONTROLLER["REST Controllers"]
    CONTROLLER --> SERVICE["Business Services"]
    SERVICE --> REPO["Reactive Repositories"]
    REPO --> DB[("PostgreSQL")]
```

## API Endpoints

Base URL:

```text
http://localhost:8081
```

| ID | Method | Endpoint | Description |
|---|---|---|---|
| O1 | GET | /api/v1/orders/{orderId} | Retrieve order details |
| O2 | GET | /api/v1/customers/{id} | Retrieve customer profile |
| O3 | GET | /api/v1/customers/{id}/orders | Retrieve customer orders |
| O4 | GET | /api/v1/orders/{orderId}/items | Retrieve order items |
| O5 | POST | /api/v1/orders | Create an order |
| O6 | PATCH | /api/v1/orders/{orderId}/status | Update order status |
| O7 | POST | /api/v1/customers | Create customer profile |
| O8 | GET | /api/v1/products | Retrieve product catalog |

## Database Design

The service maintains its own PostgreSQL database.

### Tables

| Table | Responsibility |
|---|---|
| customers | Customer profile information |
| products | Product catalog and current prices |
| orders | Customer orders and order status |
| order_items | Purchased products and price snapshots |

### Entity Relationships

```mermaid
erDiagram
    CUSTOMERS ||--o{ ORDERS : places
    ORDERS ||--o{ ORDER_ITEMS : contains
    PRODUCTS ||--o{ ORDER_ITEMS : referenced_by
```

## Business Rules

- Every order belongs to a valid customer.
- Every order item references a valid product.
- Product prices are retrieved from the database.
- Order totals are calculated by the server.
- Order creation and item creation are transactional.
- Order items preserve the product price at purchase time.
- Duplicate products and invalid quantities are rejected.
- Order status transitions follow configured business rules.
- Version-based updates prevent stale concurrent modifications.
- Customers can retrieve only their own protected order information.

## Example API Request

Retrieve order details:

```http
GET /api/v1/orders/ORD-1001
Authorization: Bearer <access_token>
```

Illustrative response:

```json
{
    "orderId": "ORD-1001",
    "customerId": "CUST-101",
    "orderDate": "2026-12-10T18:00:00Z",
    "status": "SHIPPED",
    "totalAmount": 129.99,
    "currency": "USD",
    "version": 0,
    "items": [
        {
            "orderItemId": "ITEM-1001",
            "productId": "PROD-101",
            "name": "Wireless Headphones",
            "quantity": 1,
            "unitPrice": 129.99
        }
    ]
}
```

## Authentication and Authorization

The service validates JWTs issued by the Retail Auth Service using an RSA public key.

Authorization is enforced using authenticated user claims, roles and customer ownership.

Customers are restricted to their own order and profile information. Authorized operational roles can access permitted business operations.

The internal customer creation endpoint currently uses a simplified development configuration and requires service-to-service authentication before production deployment.

## Project Structure

```text
src/
└── main/
    ├── java/
    │   └── com/retailops/retail_order_service/
    │       ├── controllers/
    │       ├── dtos/
    │       │   ├── requests/
    │       │   └── responses/
    │       ├── entities/
    │       ├── exceptions/
    │       ├── mappers/
    │       ├── repositories/
    │       ├── services/
    │       └── security/
    └── resources/
        └── application.properties
```

## Getting Started

### Prerequisites

- Java 21 or the Java version specified in pom.xml
- Maven
- PostgreSQL
- Retail Auth Service RSA public key

### Clone Repository

```bash
git clone https://github.com/MalathiBoggavarapu/retail-order-service.git

cd retail-order-service
```

### Configure Database

Configure the PostgreSQL connection using application.properties or environment variables.

Example:

```properties
spring.application.name=retail-order-service
server.port=8081

spring.r2dbc.url=${DB_URL}
spring.r2dbc.username=${DB_USERNAME}
spring.r2dbc.password=${DB_PASSWORD}
```

Create the required database tables and load development test data.

Configure the JWT public key according to the service security configuration.

### Run Application

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux or macOS:

```bash
./mvnw spring-boot:run
```

### API Documentation

```text
http://localhost:8081/swagger-ui.html
```

## Integration with Agentic AI

The RetailOps AI Customer Support Agent invokes this service through asynchronous HTTPX clients and LangChain tools.

The service provides actual business data for answering customer questions related to order status, purchase history, purchased products and order amounts.

Customer authorization is enforced by this service rather than relying on the AI model.

## Future Enhancements

- Idempotent order creation
- Order cancellation
- Returns and refunds
- Pagination and advanced filtering
- Event-driven order processing
- Service-to-service authentication
- Distributed tracing
- Automated integration testing
- Docker and cloud deployment

## Project Status

Functional MVP completed for local development and integration with the RetailOps Agentic AI application.

## Author

Malathi Boggavarapu

Enterprise Software Engineering | Solution Architecture | Agentic AI | Cloud Computing

GitHub: https://github.com/MalathiBoggavarapu
