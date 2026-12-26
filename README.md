# BankPulse – Enterprise Banking & Transaction Management System

BankPulse is a Java-based banking backend built using Spring Boot and PostgreSQL. It provides REST APIs for account management, deposits, withdrawals, fund transfers, balance enquiries and transaction history.

## Features

- Bank account creation and management
- Deposits and withdrawals
- Account-to-account fund transfers
- Automatic transaction history tracking
- Persistent data storage using PostgreSQL
- Transaction management using `@Transactional`
- Request validation using Jakarta Bean Validation
- Custom exceptions and centralized error handling
- API key authentication using a servlet filter
- Interactive API documentation using Swagger UI
- Automated service-layer testing with JUnit and Mockito
- Isolated H2 database configuration for testing
- Environment-based credential management

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Backend framework |
| Spring Data JPA | Database access |
| Hibernate | Object-relational mapping |
| PostgreSQL | Persistent application database |
| H2 | In-memory testing database |
| Jakarta Bean Validation | Request validation |
| Swagger / OpenAPI | API documentation |
| JUnit and Mockito | Automated testing |
| Maven | Dependency and build management |
| Postman | API testing |
| Git and GitHub | Version control |

## System Architecture

```text
Client (Swagger / Postman)
          |
     API Key Filter
          |
     REST Controller
          |
      Service Layer
          |
    Repository Layer
          |
    PostgreSQL Database
```

The application follows a layered architecture that separates authentication, request handling, business logic and database operations.

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/accounts` | Create an account |
| GET | `/accounts` | Retrieve all accounts |
| GET | `/accounts/{id}` | Retrieve account details |
| GET | `/accounts/{id}/balance` | Retrieve account balance |
| POST | `/accounts/{id}/deposit` | Deposit money |
| POST | `/accounts/{id}/withdraw` | Withdraw money |
| POST | `/accounts/{id}/transfer` | Transfer funds |
| GET | `/accounts/{id}/transactions` | Retrieve transaction history |

## Example API Requests

All account endpoints require the following HTTP header:

```text
X-API-KEY: your-configured-api-key
```

### Create Account

POST `/accounts`

```json
{
    "holderName": "Rahul"
}
```

### Deposit

POST `/accounts/1/deposit`

```json
{
    "amount": 5000
}
```

### Withdraw

POST `/accounts/1/withdraw`

```json
{
    "amount": 500
}
```

### Fund Transfer

POST `/accounts/1/transfer`

```json
{
    "toAccountId": 2,
    "amount": 1000
}
```

Both accounts must exist, and the sender must have sufficient funds.

### Retrieve Account Information

```text
GET /accounts
GET /accounts/1
GET /accounts/1/balance
GET /accounts/1/transactions
```

Replace the example account IDs with actual generated IDs.

## HTTP Status Codes

| Status | Description |
|---|---|
| 200 OK | Successful operation |
| 201 Created | Account successfully created |
| 400 Bad Request | Invalid input or insufficient funds |
| 401 Unauthorized | Invalid or missing API key |
| 404 Not Found | Account does not exist |

Example validation response:

```json
{
    "status": 400,
    "error": "Validation failed",
    "errors": {
        "amount": "Amount must be greater than zero"
    }
}
```

## Database Design

### Accounts

- ID — Primary key
- Holder name
- Balance

### Transactions

- ID — Primary key
- Transaction type
- Amount
- Timestamp
- Account ID — Foreign key

An account can have multiple transaction records, forming a one-to-many relationship.

### Supported Transaction Types

- DEPOSIT
- WITHDRAWAL
- TRANSFER_IN
- TRANSFER_OUT

## Database Environments

| Environment | Database | Storage |
|---|---|---|
| Main application | PostgreSQL | Persistent |
| Spring Boot context testing | H2 | Temporary |
| Mockito unit testing | Mock repositories | No real database |

The application preserves account and transaction data across restarts. Automated tests use isolated dependencies and do not modify the main PostgreSQL database.

## Getting Started

### Prerequisites

- Java 21
- PostgreSQL
- Git
- Maven or the included Maven wrapper
- pgAdmin 4 (optional)

### Clone the Repository

```bash
git clone https://github.com/fasiali/BankPulse.git
cd BankPulse
```

### PostgreSQL Setup

1. Install and start PostgreSQL.
2. Create a login role named `bankpulse_user` with a password.
3. Create a database named `bankpulse`.
4. Set `bankpulse_user` as the database owner.

The default application database connection is:

```text
jdbc:postgresql://localhost:5432/bankpulse
```

Hibernate automatically creates and updates the required tables during local development.

### Configure Environment Variables

Windows PowerShell:

```powershell
$env:BANKPULSE_DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Database password" -AsSecureString)).Password
$env:BANKPULSE_API_KEY = "your-local-api-key"
```

Linux or macOS:

```bash
read -rs -p "Database password: " BANKPULSE_DB_PASSWORD
export BANKPULSE_DB_PASSWORD
export BANKPULSE_API_KEY="your-local-api-key"
```

Database passwords and actual API keys should never be committed to version control.

### Run the Application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux or macOS:

```bash
./mvnw spring-boot:run
```

Application URL: http://localhost:8080

## Swagger API Documentation

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI specification: http://localhost:8080/v3/api-docs

Click Authorize in Swagger UI and enter the configured API key to access protected endpoints.

## Automated Testing

The AccountService is tested using JUnit and Mockito.

Implemented unit tests:

1. Successful deposit
2. Successful withdrawal
3. Withdrawal with insufficient funds
4. Deposit to a nonexistent account
5. Successful fund transfer
6. Negative deposit amount
7. Account balance retrieval

An additional Spring Boot context-loading test uses the isolated H2 test profile.

Run all tests:

```powershell
.\mvnw.cmd clean test
```

Or:

```bash
mvn test
```

Build the application:

```bash
mvn clean package
```

The Mockito tests verify business logic and repository interactions without requiring a real database connection.

## Project Evolution

### Week 1 — Java Console Application

Implemented account creation, deposits and withdrawals using OOP, ArrayList, Scanner and basic input validation.

### Week 2 — Transaction History and File Persistence

Added transaction records, timestamps, transaction types and file-based storage.

### Week 3 — Spring Boot REST API

Migrated to Spring Boot, Spring Data JPA and H2. Implemented REST APIs, layered architecture, DTOs and transactional fund transfers.

### Week 4 — Validation, Testing and API Documentation

Implemented Bean Validation, custom exceptions, global exception handling, balance retrieval, Swagger UI, JUnit and Mockito tests, and API key authentication.

### Post-Internship Enhancement — PostgreSQL Migration

- Migrated the main application from H2 to PostgreSQL.
- Implemented persistent relational database storage.
- Created a dedicated database user.
- Externalized database credentials using environment variables.
- Configured a separate H2 testing profile.
- Verified data persistence across application restarts.

## Future Improvements

- BigDecimal-based monetary calculations
- Spring Security and JWT authentication
- Banker login and role-based authorization
- Database locking and concurrency protection
- Database schema versioning with migration scripts
- Additional integration and security tests
- Banking management dashboard
- Application deployment

## Disclaimer

BankPulse is an educational banking backend developed to demonstrate Java and Spring Boot development skills. It is not intended for processing real financial transactions.

## Author

Fasi Ali

GitHub: https://github.com/fasiali

Originally developed as part of the four-week Java / Spring Boot Virtual Internship at SkillMe and independently extended beyond the internship requirements.