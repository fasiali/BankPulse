# BankPulse – Enterprise Banking & Transaction Management System

BankPulse is a Java-based banking backend built with Spring Boot. It provides REST APIs for account management, deposits, withdrawals, fund transfers, balance enquiries and transaction history.

## Features

- Bank account creation and management
- Deposits and withdrawals
- Account-to-account fund transfers
- Automatic transaction history tracking
- Transaction management using @Transactional
- Request validation using Jakarta Bean Validation
- Custom exceptions and centralized error handling
- API key authentication using a servlet filter
- Interactive API documentation using Swagger UI
- Automated service-layer testing with JUnit and Mockito

## Tech Stack

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- H2 Database
- Jakarta Bean Validation
- Springdoc OpenAPI and Swagger UI
- JUnit and Mockito
- Maven
- Postman
- Git and GitHub

## System Architecture

Client → API Key Filter → REST Controller → Service Layer → Repository Layer → H2 Database

The application follows a layered architecture that separates authentication, request handling, business logic and database operations.

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /accounts | Create an account |
| GET | /accounts | Retrieve all accounts |
| GET | /accounts/{id} | Retrieve account details |
| GET | /accounts/{id}/balance | Retrieve account balance |
| POST | /accounts/{id}/deposit | Deposit money |
| POST | /accounts/{id}/withdraw | Withdraw money |
| POST | /accounts/{id}/transfer | Transfer funds |
| GET | /accounts/{id}/transactions | Retrieve transaction history |

## Example API Requests

All account endpoints require the X-API-KEY request header.

### Create Account

POST /accounts

```json
{
    "holderName": "Rahul"
}
```

### Deposit Money

POST /accounts/1/deposit

```json
{
    "amount": 5000
}
```

### Withdraw Money

POST /accounts/1/withdraw

```json
{
    "amount": 500
}
```

### Transfer Funds

POST /accounts/1/transfer

```json
{
    "toAccountId": 2,
    "amount": 1000
}
```

Both accounts must exist, and the sender must have sufficient funds.

### Retrieve All Accounts

GET /accounts

### Retrieve Account Details

GET /accounts/1

### Retrieve Balance

GET /accounts/1/balance

### Retrieve Transaction History

GET /accounts/1/transactions

GET requests do not require a request body. Replace the example account IDs with actual generated IDs.

## HTTP Status Codes

| Status | Description |
|---|---|
| 200 OK | Successful operation |
| 201 Created | Account created |
| 400 Bad Request | Invalid input or insufficient funds |
| 401 Unauthorized | Invalid or missing API key |
| 404 Not Found | Account does not exist |

Example validation error:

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

An account can have multiple transaction records.

Supported transaction types:

- DEPOSIT
- WITHDRAWAL
- TRANSFER_IN
- TRANSFER_OUT

## Getting Started

### Prerequisites

- Java 21
- Git
- Maven or the included Maven wrapper

### Clone the Repository

```bash
git clone https://github.com/fasiali/BankPulse.git
cd BankPulse
```

### Configure API Authentication

Set the BANKPULSE_API_KEY environment variable before starting the application.

Windows PowerShell:

```powershell
$env:BANKPULSE_API_KEY = "your-local-api-key"
```

Linux or macOS:

```bash
export BANKPULSE_API_KEY="your-local-api-key"
```

Send this