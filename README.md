# Finance Data Processing & Access Control Backend

A production-grade backend for a finance dashboard system built with **Java 17**, **Spring Boot 3.2**, **PostgreSQL**, and **JWT authentication**.

---

## Tech Stack

| Layer        | Technology                          |
|--------------|-------------------------------------|
| Language     | Java 17                             |
| Framework    | Spring Boot 3.2                     |
| Security     | Spring Security + JWT (jjwt 0.11.5) |
| Database     | PostgreSQL                          |
| ORM          | Spring Data JPA / Hibernate         |
| Validation   | Jakarta Bean Validation             |
| API Docs     | SpringDoc OpenAPI 2 (Swagger UI)    |
| Build Tool   | Maven                               |
| Utilities    | Lombok                              |

---

## Project Structure

```
src/main/java/com/finance/backend/
├── config/
│   ├── DataSeeder.java          # Seeds default users on startup
│   ├── OpenApiConfig.java       # Swagger / OpenAPI configuration
│   └── SecurityConfig.java      # Spring Security + JWT filter chain
├── controller/
│   ├── AuthController.java      # POST /api/auth/login
│   ├── DashboardController.java # GET  /api/dashboard/summary
│   ├── RecordController.java    # CRUD /api/records
│   └── UserController.java      # CRUD /api/users
├── dto/
│   ├── request/                 # Validated input DTOs
│   └── response/                # Output DTOs (ApiResponse wrapper)
├── entity/
│   ├── FinancialRecord.java     # Financial entry (soft-delete)
│   └── User.java                # System user
├── enums/
│   ├── Role.java                # VIEWER, ANALYST, ADMIN
│   └── TransactionType.java     # INCOME, EXPENSE
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── DuplicateResourceException.java
│   └── ResourceNotFoundException.java
├── repository/
│   ├── FinancialRecordRepository.java  # Filtering + aggregation queries
│   └── UserRepository.java
├── security/
│   ├── JwtAuthFilter.java       # Reads Bearer token from headers
│   ├── JwtUtil.java             # Token generation & validation
│   └── UserDetailsServiceImpl.java
└── service/
    ├── AuthService.java / impl/AuthServiceImpl.java
    ├── DashboardService.java / impl/DashboardServiceImpl.java
    ├── RecordService.java / impl/RecordServiceImpl.java
    └── UserService.java / impl/UserServiceImpl.java
```

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL 13+

### 1. Create the database

```sql
CREATE DATABASE finance_db;
```

### 2. Configure the application

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/finance_db
spring.datasource.username=postgres
spring.datasource.password=yourpassword
```

### 3. Build and run

```bash
mvn clean install
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.

### 4. Swagger UI

Open **http://localhost:8080/swagger-ui.html** to browse and test all endpoints interactively.

---

## Default Seeded Users

On first startup, three users are automatically created:

| Name           | Email                   | Password     | Role    |
|----------------|-------------------------|--------------|---------|
| System Admin   | admin@finance.local     | admin123     | ADMIN   |
| Sample Analyst | analyst@finance.local   | analyst123   | ANALYST |
| Sample Viewer  | viewer@finance.local    | viewer123    | VIEWER  |

> ⚠️ Change these credentials before any real deployment.

---

## Roles & Permissions

| Action                          | VIEWER | ANALYST | ADMIN |
|---------------------------------|--------|---------|-------|
| Login                           | ✅     | ✅      | ✅    |
| View financial records (GET)    | ✅     | ✅      | ✅    |
| Create / Update / Delete records| ❌     | ❌      | ✅    |
| View dashboard summary          | ❌     | ✅      | ✅    |
| Manage users                    | ❌     | ❌      | ✅    |

---

## API Reference

### Authentication

| Method | Endpoint          | Description         | Auth Required |
|--------|-------------------|---------------------|---------------|
| POST   | `/api/auth/login` | Login, get JWT token | No           |

**Login request:**
```json
{
  "email": "admin@finance.local",
  "password": "admin123"
}
```

**Login response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "<jwt>",
    "tokenType": "Bearer",
    "email": "admin@finance.local",
    "name": "System Admin",
    "role": "ADMIN"
  }
}
```

Use the token in subsequent requests:
```
Authorization: Bearer <token>
```

---

### Financial Records

| Method | Endpoint           | Description                     | Role     |
|--------|--------------------|---------------------------------|----------|
| POST   | `/api/records`     | Create a record                 | ADMIN    |
| GET    | `/api/records`     | List records (filter/paginate)  | All      |
| GET    | `/api/records/{id}`| Get record by ID                | All      |
| PUT    | `/api/records/{id}`| Update a record                 | ADMIN    |
| DELETE | `/api/records/{id}`| Soft-delete a record            | ADMIN    |

**Query parameters for GET /api/records:**
| Parameter   | Type   | Description                        |
|-------------|--------|------------------------------------|
| `type`      | String | `INCOME` or `EXPENSE`              |
| `category`  | String | Partial match on category          |
| `startDate` | Date   | From date (yyyy-MM-dd)             |
| `endDate`   | Date   | To date (yyyy-MM-dd)               |
| `search`    | String | Searches notes and category        |
| `page`      | int    | Page number (0-indexed)            |
| `size`      | int    | Page size (default 20)             |
| `sort`      | String | Sort field, e.g. `date,desc`       |

**Create record body:**
```json
{
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2024-03-01",
  "notes": "March salary"
}
```

---

### Dashboard

| Method | Endpoint                 | Description              | Role              |
|--------|--------------------------|--------------------------|-------------------|
| GET    | `/api/dashboard/summary` | Full dashboard analytics | ANALYST, ADMIN    |

**Response includes:**
- `totalIncome` / `totalExpenses` / `netBalance`
- `categoryTotals` — per-category breakdown
- `monthlyTrends` — last 6 months of income vs. expense
- `recentActivity` — last 10 records

---

### User Management

| Method | Endpoint        | Description               | Role  |
|--------|-----------------|---------------------------|-------|
| POST   | `/api/users`    | Create a user             | ADMIN |
| GET    | `/api/users`    | List all users (paginated)| ADMIN |
| GET    | `/api/users/{id}` | Get user by ID          | ADMIN |
| PUT    | `/api/users/{id}` | Update user             | ADMIN |
| DELETE | `/api/users/{id}` | Delete user             | ADMIN |

---

## Key Design Decisions

### Soft Delete
Financial records are never hard-deleted. A `deleted` boolean flag is set to `true`, preserving the audit trail while hiding records from all queries. This is standard practice in financial systems.

### Consistent API Response Envelope
Every response is wrapped in an `ApiResponse<T>` object:
```json
{
  "success": true,
  "message": "...",
  "data": { ... },
  "timestamp": "2024-03-01T10:00:00"
}
```
This gives the frontend a predictable contract regardless of the endpoint.

### Role Enforcement — Two Layers
1. **URL-level** in `SecurityConfig` — broad rules (e.g. all mutations to `/api/records` require ADMIN)
2. **Method-level** via `@PreAuthorize` — fine-grained per-endpoint control

### Pagination & Search
All list endpoints support Spring's `Pageable`. Records support five filter dimensions (type, category, date range, free-text search) via a single JPQL query.

### JWT Stateless Auth
No server-side sessions. Every request carries a self-contained JWT. Token expiry defaults to 24 hours (`app.jwt.expiration-ms=86400000`).

---

## Assumptions Made

1. A **VIEWER** can see individual records but not dashboard analytics — dashboards require at minimum ANALYST.
2. **Category** is a free-text string (not a separate table) to keep the schema simple.
3. **Soft delete** is used for records but **hard delete** for users, since there is no foreign key from records to users beyond audit tracking.
4. The JWT secret is stored in `application.properties` for simplicity; in production this should come from environment variables or a secrets manager.
5. Amounts are stored as `DECIMAL(15,2)` — sufficient for most financial use cases without floating-point errors.

---

## Environment Variables (Production)

For production, override these via environment variables:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://prod-host:5432/finance_db
SPRING_DATASOURCE_USERNAME=prod_user
SPRING_DATASOURCE_PASSWORD=strong_password
APP_JWT_SECRET=your-256-bit-secret-here
```
