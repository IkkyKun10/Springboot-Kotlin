<div align="center">

# Spring Boot Kotlin RESTful API

**A clean, layered Product Management RESTful API built with Kotlin, Spring Boot 3, Spring Data JPA, and PostgreSQL — secured with API Key authentication and ready for Docker.**

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17.4-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)

</div>

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Option 1: Run with Docker Compose](#option-1-run-with-docker-compose)
  - [Option 2: Run Locally with Gradle](#option-2-run-locally-with-gradle)
- [Configuration](#configuration)
- [Authentication](#authentication)
- [API Reference](#api-reference)
  - [Create Product](#1-create-product)
  - [Get Product by ID](#2-get-product-by-id)
  - [Update Product](#3-update-product)
  - [List Products](#4-list-products)
  - [Delete Product](#5-delete-product)
  - [Error Responses](#error-responses)
- [Testing](#testing)

---

## Features

- **Full CRUD Operations** for Product management (`/api/v1/product` & `/api/v1/products`)
- **Pagination Support** on product listing (`page` and `size` query parameters)
- **API Key Authentication** via custom `WebRequestInterceptor` (`X-Api-Key` header) with automatic default key seeding (`SECRET`) on startup
- **Request Validation** using Jakarta Bean Validation (`@NotBlank`, `@NotNull`, `@Min`)
- **Centralized Error Handling** via `@RestControllerAdvice` with consistent `WebResponse<T>` envelopes
- **Containerized Setup** with `Dockerfile` and `docker-compose.yml` for app + PostgreSQL

---

## Tech Stack

| Category | Technology | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `1.9.25` |
| **Runtime** | Java (OpenJDK) | `17` |
| **Framework** | Spring Boot (Web, Data JPA, Validation) | `3.4.3` |
| **Database** | PostgreSQL | `17.4` |
| **Build Tool** | Gradle (Kotlin DSL) | Wrapper included |
| **Containerization** | Docker & Docker Compose | `postgres:17.4-alpine3.21` |

---

## Architecture

Every incoming HTTP request passes through `ApiKeyInterceptor` before reaching `ProductController`, which delegates business logic and validation to `ProductServiceImpl` and persists data via Spring Data JPA repositories.

```mermaid
flowchart LR
    Client["Client"] -->|X-Api-Key| Interceptor["ApiKeyInterceptor"]
    Interceptor -->|Invalid / Missing| Error["ErrorController (401)"]
    Interceptor -->|Valid| Controller["ProductController"]
    Controller --> Service["ProductServiceImpl"]
    Service --> Validator["ValidationUtil"]
    Service --> Repo["ProductRepository"]
    Interceptor --> ApiKeyRepo["ApiKeyRepository"]
    Repo --> DB[("PostgreSQL")]
    ApiKeyRepo --> DB
```

---

## Project Structure

```text
Springboot-Kotlin/
├── Dockerfile
├── docker-compose.yml
├── build.gradle.kts
├── testing.http                                  # Ready-to-run HTTP client requests
└── src/
    ├── main/
    │   ├── kotlin/com/riezki/springboot/Springboot_Kotlin/
    │   │   ├── SpringbootKotlinApplication.kt    # Application entry point
    │   │   ├── auth/
    │   │   │   ├── ApiKeyConfigurer.kt           # Registers API key interceptor
    │   │   │   └── ApiKeyInterceptor.kt          # Validates X-Api-Key header
    │   │   ├── config/
    │   │   │   └── ApiKeySeeder.kt               # Seeds default API key ("SECRET")
    │   │   ├── controller/
    │   │   │   ├── ProductController.kt          # Product REST endpoints
    │   │   │   └── ErrorController.kt            # Global exception handler
    │   │   ├── entity/
    │   │   │   ├── Product.kt                    # JPA Product entity
    │   │   │   └── ApiKey.kt                     # JPA ApiKey entity
    │   │   ├── error/
    │   │   │   ├── NotFoundException.kt
    │   │   │   └── UnauthorizedException.kt
    │   │   ├── model/
    │   │   │   ├── CreateProductRequest.kt
    │   │   │   ├── UpdateProductRequest.kt
    │   │   │   ├── ListProductRequest.kt
    │   │   │   ├── ProductResponse.kt
    │   │   │   └── WebResponse.kt
    │   │   ├── repository/
    │   │   │   ├── ProductRepository.kt
    │   │   │   └── ApiKeyRepository.kt
    │   │   ├── service/
    │   │   │   ├── ProductService.kt
    │   │   │   └── impl/ProductServiceImpl.kt
    │   │   └── validate/
    │   │       └── ValidationUtil.kt
    │   └── resources/
    │       └── application.properties
    └── test/
        └── kotlin/com/riezki/springboot/Springboot_Kotlin/
            └── SpringbootKotlinApplicationTests.kt
```

---

## Getting Started

### Prerequisites

- **Java 17+** (if running locally without Docker)
- **PostgreSQL** (or **Docker & Docker Compose**)

### Option 1: Run with Docker Compose

1. **Build the application JAR** (required by `Dockerfile`):

   ```bash
   ./gradlew bootJar
   ```

2. **Build and start the containers**:

   ```bash
   docker compose up -d
   ```

   This starts PostgreSQL on port `5432` and the Spring Boot API on `http://localhost:8080`.

### Option 2: Run Locally with Gradle

1. **Start a PostgreSQL instance** (or launch only the DB service via Docker):

   ```bash
   docker compose up -d kotlin-restful-api-postgres
   ```

2. **Run the Spring Boot application**:

   ```bash
   ./gradlew bootRun
   ```

   The server will start on `http://localhost:8080`.

---

## Configuration

Database settings in `src/main/resources/application.properties` support environment variable overrides with sensible local defaults:

| Environment Variable | Description | Default Value |
| :--- | :--- | :--- |
| `DATABASE_URL` | JDBC connection URL | `jdbc:postgresql://localhost:5432/restful-api` |
| `DATABASE_USERNAME` | PostgreSQL username | `user` |
| `DATABASE_PASSWORD` | PostgreSQL password | `kotlin` |

---

## Authentication

All endpoints require an `X-Api-Key` HTTP header validated against the `api_keys` table.

On startup, `ApiKeySeeder` automatically seeds a default development API key if it does not already exist:

```http
X-Api-Key: SECRET
```

> **Note:** Replace or remove the seeded key before deploying to production.

---

## API Reference

All responses are wrapped in a standard `WebResponse<T>` JSON envelope:

```json
{
  "code": 200,
  "status": "Success",
  "data": {}
}
```

| Method | Endpoint | Description | Auth |
| :--- | :--- | :--- | :---: |
| `POST` | `/api/v1/product` | Create a new product | `X-Api-Key` |
| `GET` | `/api/v1/products/{id}` | Get a product by ID | `X-Api-Key` |
| `PUT` | `/api/v1/products/{id}` | Update an existing product | `X-Api-Key` |
| `GET` | `/api/v1/products` | List products (paginated) | `X-Api-Key` |
| `DELETE` | `/api/v1/products/{id}` | Delete a product by ID | `X-Api-Key` |

---

### 1. Create Product

- **Endpoint:** `POST /api/v1/product`
- **Headers:** `Content-Type: application/json`, `Accept: application/json`, `X-Api-Key: SECRET`
- **Validation Rules:**
  - `id`: required, non-blank string
  - `name`: required, non-blank string
  - `price`: required, `>= 1`
  - `quantity`: required, `>= 0`

**Example Request:**

```bash
curl -X POST http://localhost:8080/api/v1/product \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -H "X-Api-Key: SECRET" \
  -d '{
    "id": "A0022",
    "name": "Android TV",
    "price": 4000000,
    "quantity": 100
  }'
```

**Success Response (`200 OK`):**

```json
{
  "code": 200,
  "status": "Success",
  "data": {
    "id": "A0022",
    "name": "Android TV",
    "price": 4000000,
    "quantity": 100,
    "createdAt": "2026-12-05T12:00:00.000+00:00",
    "updatedAt": null
  }
}
```

---

### 2. Get Product by ID

- **Endpoint:** `GET /api/v1/products/{id}`
- **Headers:** `Accept: application/json`, `X-Api-Key: SECRET`

**Example Request:**

```bash
curl -X GET http://localhost:8080/api/v1/products/A0022 \
  -H "Accept: application/json" \
  -H "X-Api-Key: SECRET"
```

**Success Response (`200 OK`):**

```json
{
  "code": 200,
  "status": "Success",
  "data": {
    "id": "A0022",
    "name": "Android TV",
    "price": 4000000,
    "quantity": 100,
    "createdAt": "2026-12-05T12:00:00.000+00:00",
    "updatedAt": null
  }
}
```

---

### 3. Update Product

- **Endpoint:** `PUT /api/v1/products/{id}`
- **Headers:** `Content-Type: application/json`, `Accept: application/json`, `X-Api-Key: SECRET`
- **Validation Rules:**
  - `name`: required, non-blank string
  - `price`: required, `>= 1`
  - `quantity`: required, `>= 0`

**Example Request:**

```bash
curl -X PUT http://localhost:8080/api/v1/products/A0022 \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -H "X-Api-Key: SECRET" \
  -d '{
    "name": "Android SmartTv",
    "price": 3747759599,
    "quantity": 100
  }'
```

**Success Response (`200 OK`):**

```json
{
  "code": 200,
  "status": "Success",
  "data": {
    "id": "A0022",
    "name": "Android SmartTv",
    "price": 3747759599,
    "quantity": 100,
    "createdAt": "2026-12-05T12:00:00.000+00:00",
    "updatedAt": "2026-12-05T12:05:00.000+00:00"
  }
}
```

---

### 4. List Products

- **Endpoint:** `GET /api/v1/products`
- **Headers:** `Accept: application/json`, `X-Api-Key: SECRET`
- **Query Parameters:**
  - `page` (optional, default: `0`) — Zero-based page index
  - `size` (optional, default: `10`) — Number of items per page

**Example Request:**

```bash
curl -X GET "http://localhost:8080/api/v1/products?page=0&size=5" \
  -H "Accept: application/json" \
  -H "X-Api-Key: SECRET"
```

**Success Response (`200 OK`):**

```json
{
  "code": 200,
  "status": "Success",
  "data": [
    {
      "id": "A0022",
      "name": "Android SmartTv",
      "price": 3747759599,
      "quantity": 100,
      "createdAt": "2026-12-05T12:00:00.000+00:00",
      "updatedAt": "2026-12-05T12:05:00.000+00:00"
    }
  ]
}
```

---

### 5. Delete Product

- **Endpoint:** `DELETE /api/v1/products/{id}`
- **Headers:** `Accept: application/json`, `X-Api-Key: SECRET`

**Example Request:**

```bash
curl -X DELETE http://localhost:8080/api/v1/products/A0022 \
  -H "Accept: application/json" \
  -H "X-Api-Key: SECRET"
```

**Success Response (`200 OK`):**

```json
{
  "code": 200,
  "status": "Success",
  "data": "Product Deleted with ID A0022"
}
```

---

### Error Responses

| HTTP Status | Trigger | Example Response |
| :--- | :--- | :--- |
| `400 Bad Request` | Request body fails validation | `{"code": 400, "status": "Bad Request", "data": "<validation message>"}` |
| `401 Unauthorized` | Missing or invalid `X-Api-Key` header | `{"code": 401, "status": "Unauthorized", "data": "Please put your API Key"}` |
| `404 Not Found` | Product ID does not exist | `{"code": 404, "status": "Not Found", "data": "Data Not Found"}` |

---

## Testing

- **Unit & Integration Tests:**

  ```bash
  ./gradlew test
  ```

- **Manual HTTP Testing:**

  Use [testing.http](testing.http) directly inside IntelliJ IDEA or VS Code (with the REST Client extension) to exercise all endpoints and edge cases.
