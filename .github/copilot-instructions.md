# Project Context

This is an enterprise-style Banking application developed using Java 21 and Spring Boot. The application will gradually evolve into a microservices-based banking platform.

# Technology Stack
- Java 21
- Spring Boot
- Maven
- Spring Web
- Jakarta Bean Validation
- JUnit 5
- Mockito

# Architecture Guidelines
Follow layered architecture: Controller, Service, Repository, DTO, and Domain/model layers. Keep business logic inside the service layer. Controllers must not contain business logic.

# Java Coding Standards
- Use meaningful class and method names.
- Follow SOLID principles.
- Prefer constructor injection.
- Use appropriate Java 21 features.
- Avoid unnecessary code duplication.
- Use Optional appropriately.
- Use BigDecimal for monetary calculations.
- Avoid hardcoded business configurations.

# Spring Boot Standards
- Use RESTful API conventions.
- Use appropriate HTTP status codes.
- Use DTOs for API requests and responses.
- Apply Jakarta Bean Validation.
- Implement centralized exception handling.
- Keep controllers lightweight.

# Testing Standards
- Use JUnit 5.
- Use Mockito for unit testing.
- Write tests for positive and negative scenarios.
- Test business logic independently.
- Ensure existing tests continue to pass.

# Security Standards
- Never hardcode credentials or API keys.
- Never expose sensitive customer information.
- Validate incoming requests.
- Do not bypass authorization checks.
- Do not introduce insecure configurations.

# Development Rules
- Analyse existing code before making changes.
- Reuse existing project conventions.
- Do not modify unrelated files.
- Do not introduce new dependencies without justification.
- Explain architectural decisions.
- Run relevant tests after implementation.
- Report any tests that could not be executed.

# Response Expectations
When implementing a feature, explain: problem, proposed design, files changed, implementation details, unit test coverage, execution results, and trade-offs.