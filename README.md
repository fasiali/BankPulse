# BankPulse – Banking & Transaction Management System

BankPulse is a Java-based banking backend application built using Spring Boot, Spring Data JPA and H2 Database. It provides REST APIs for account management, deposits, withdrawals, fund transfers and transaction history.

## Features

- Create and retrieve bank accounts
- Deposit and withdraw money
- Account-to-account fund transfers
- Automatic transaction history tracking
- Input validation and insufficient balance handling
- Global exception handling with appropriate HTTP status codes
- Transaction management using `@Transactional`
- Relational database integration using JPA and Hibernate
- Request and response DTOs

## Tech Stack

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- H2 Database
- REST APIs
- Maven
- Postman
- Git and GitHub

## System Architecture

Client → REST Controller → Service Layer → Repository Layer → H2 Database

The application follows a layered architecture that separates API handling, business logic and database operations.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /accounts | Create an account |
| GET | /accounts | Retrieve all accounts |
| GET | /accounts/{id} | Retrieve an account |
| POST | /accounts/{id}/deposit | Deposit money |
| POST | /accounts/{id}/withdraw | Withdraw money |
| POST | /accounts/{id}/transfer | Transfer funds |
| GET | /accounts/{id}/transactions | Retrieve transaction history |

## Database Design

**Accounts Table**
- ID (Primary Key)
- Holder Name
- Balance

**Transactions Table**
- ID (Primary Key)
- Amount
- Transaction Type
- Timestamp
- Account ID (Foreign Key)

The entities follow a one-to-many relationship between accounts and transactions.

## Transaction Types

- DEPOSIT
- WITHDRAWAL
- TRANSFER_IN
- TRANSFER_OUT

## Project Evolution

### Week 1 — Core Java
Implemented a console-based banking application using OOP, collections and input validation.

### Week 2 — Transaction History and File Storage
Added transaction tracking, timestamps and file-based data persistence.

### Week 3 — Spring Boot REST API
Migrated the application to a Spring Boot backend with REST APIs, JPA, H2, DTOs and global exception handling. Implemented transactional account-to-account fund transfers as an additional feature.

## How to Run

1. Clone the repository.
2. Ensure Java 21 is installed.
3. Open the project in IntelliJ IDEA.
4. Run the following Maven command:

`mvn spring-boot:run`

Alternatively, on Windows:

`.\mvnw.cmd spring-boot:run`

Application URL: http://localhost:8080

### H2 Console

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:bankpulse`
- Username: `sa`
- Password: Leave empty

## Testing

All seven REST endpoints were manually tested using Postman, including invalid amounts, insufficient balances, nonexistent accounts and self-transfers.

## Current Limitations

- In-memory database storage
- Double-based monetary calculations
- No authentication or authorization
- No explicit concurrency protection

## Internship

Developed as part of the Java / Spring Boot Virtual Internship at SkillMe.