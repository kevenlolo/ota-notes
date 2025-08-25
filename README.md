
# OTA Notes

A simple Spring Boot application for managing notes.

## How to Access
- path: http://localhost:8080/api/v1
- swagger: http://localhost:8080/api/v1/swagger-ui/index.html

## Features
- RESTful API for Notes
- OpenAPI/Swagger documentation
- JUnit-based test scaffold

## Data Storage
Note are saved in an in-memory implementation using static Map

## Tech Stack
- Java 17+ (recommended)
- Spring Boot 3.x
- Maven
- OpenAPI (springdoc)

## Getting Started

### Prerequisites
- Java 17 or later installed
- Maven 3.9+ installed (or use the provided Maven Wrapper)

### Build
```bash
# File: C:\Users\Dell\Development\Workspace\ota-notes\README.md
mvn clean install
```

### Run
```bash
# File: C:\Users\Dell\Development\Workspace\ota-notes\README.md
mvn spring-boot:run
```