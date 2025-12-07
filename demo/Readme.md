# RideShare Backend – Spring Boot REST API

A simple ride-sharing backend built using **Spring Boot**, **MongoDB Atlas**, and **JWT authentication**.  
This project was developed as an academic mini-project to demonstrate core backend concepts.

---

## Project Overview

The RideShare backend allows:

- Passengers to request rides
- Drivers to view and accept ride requests
- Ride completion by passenger or driver
- Secure API access using JWT and role-based authorization

---

## Features

### Core Functionality
- User registration and login
- JWT-based authentication
- Role-based access control (ROLE_USER, ROLE_DRIVER)
- Passenger can request rides
- Driver can view pending ride requests
- Driver can accept rides
- Ride completion
- Users can view their own ride history

### Technical Features
- MongoDB Atlas integration
- BCrypt password encryption
- Input validation using Jakarta Validation
- Global exception handling
- Clean layered architecture (Controller → Service → Repository)
- DTO-based request/response handling

---

## Tech Stack

- Java 17 or higher
- Spring Boot
- Spring Web
- Spring Security
- Spring Data MongoDB
- JWT (jjwt)
- MongoDB Atlas
- Maven

---

## Project Structure

```
src/main/java/org/example/rideshare/
├── config/          # Security & JWT configuration
├── controller/      # REST API endpoints
├── dto/             # Data Transfer Objects
├── exception/       # Custom exceptions & global handler
├── model/           # MongoDB entities (User, Ride)
├── repository/      # Database repositories
├── service/         # Business logic layer
└── util/            # JWT utility class
```


---

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven
- MongoDB Atlas account

---

## Configuration

### `application.yml`

```yaml
server:
  port: 8081

spring:
  application:
    name: demo
  data:
    mongodb:
      uri: mongodb+srv://<username>:<password>@<cluster>.mongodb.net/rideshare

jwt:
  secret: dGhpc2lzYXZlcnlsb25nYmFzZTY0c2VjcmV0
  expiration: 3600000
```

### Register Passenger
```curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"john","password":"1234","role":"ROLE_USER"}'
```

### Login
```curl -X POST http://localhost:8081/api/auth/login \
-H "Content-Type: application/json" \
-d '{"username":"john","password":"1234"}'
```

### Create Ride
```curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer <TOKEN>" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"A","dropLocation":"B"}'
```

## Assignment Compliance

This project satisfies all the requirements specified in the in-class RideShare backend assignment.

### Mandatory Functional Requirements
- User registration with role selection (ROLE_USER / ROLE_DRIVER)
- User login with JWT token generation
- Passenger can request a ride
- Driver can view all pending ride requests
- Driver can accept a ride
- Passenger or driver can complete a ride
- Passenger can view only their own ride history

### Technical Requirements
- Backend developed using Spring Boot
- MongoDB used as the database (MongoDB Atlas)
- Spring Data MongoDB repositories
- JWT-based authentication and authorization
- Role-based access control
- DTOs used for request and response handling
- Input validation using Jakarta Validation
- Global exception handling using `@RestControllerAdvice`
- Clean layered architecture (Controller → Service → Repository)

### Security Requirements
- Passwords encrypted using BCrypt
- JWT token required for secured endpoints
- Authorization enforced based on user role

### Submission Requirements
- Complete and functioning REST API
- Proper package and folder structure
- Source code follows clean coding practices
- All endpoints tested using curl / REST client
- README file explaining project setup and API usage




