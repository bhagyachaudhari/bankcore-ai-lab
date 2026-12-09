
# Banking Application - Agent Instructions

## Project Overview

This is a Java 21 and Spring Boot banking
application.

The application manages customer information
and will gradually evolve into a banking
microservices system.

## Architecture

Follow layered architecture:

- Controller
- Service
- Repository
- DTO
- Domain

## Build Commands

Build:
./mvnw clean package

Run tests:
./mvnw test

Run application:
./mvnw spring-boot:run

Windows equivalents:
mvnw.cmd clean package
mvnw.cmd test
mvnw.cmd spring-boot:run

## Development Guidelines

- Analyse existing code before changes.
- Follow existing naming conventions.
- Use constructor injection.
- Use BigDecimal for monetary values.
- Avoid unnecessary dependencies.
- Do not modify unrelated modules.

## Testing Guidelines

- Write JUnit 5 tests.
- Use Mockito for unit tests.
- Cover positive and negative scenarios.
- Do not claim tests passed unless they ran successfully.

## Security

- Never hardcode secrets.
- Never expose customer-sensitive information.
- Do not bypass authentication or authorization.
- Require explicit approval for consequential operations.
