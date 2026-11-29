---
last_mapped_commit: 65a5e72b2ef507f35ce0c1dab2de993f3070ef72
last_mapped_at: 2026-09-18
---
# System Architecture

**Analysis Date:** 2026-09-18

## Architectural Overview

The `exam-system` application is built as a **Feature-Driven Modular Monolith** using Spring Boot 4.0.5. Code is modularized primarily by business domain/features rather than technical layer alone, placing related Controllers, Services, Repositories, Entities, and DTOs within features packages.

```
com.example.exam_system/
├── ExamSystemApplication.java       (Main Spring Boot Entry Point)
├── common/                          (Shared cross-cutting models, enums, utils)
├── configuration/                   (Security, exception handlers, storage, validation)
└── features/                        (Domain Feature Modules)
    ├── account/
    ├── course/
    ├── exam/
    ├── exam_attempt/
    ├── flashcard/
    ├── home/
    ├── learning/
    ├── news/
    └── payment/
```

## Module Layers within Features

Each features module under `com.example.exam_system.features.<features>` follows standard layered responsibility:

1. **Controller Layer (`controller/`):** Exposes HTTP REST endpoints, validates request payloads with `@Valid`, and delegates business operations to services.
2. **Service Layer (`service/`):** Enforces business logic, domain validation, transaction boundaries (`@Transactional`), and entity state changes.
3. **Repository Layer (`repository/`):** Spring Data JPA interfaces (`JpaRepository`) providing database operations and custom JPQL/native queries and projections.
4. **Data Access & Domain Model (`entity/`):** JPA Entity classes representing database tables.
5. **DTO & Mapper Layer (`dto/`, `mapper/`):** Request/Response Data Transfer Objects mapped using MapStruct interfaces (`@Mapper`).

## Key Design Patterns & Software Design

### 1. Feature Modularization

Organizing code around features modules (`features/exam_attempt`, `features/payment`, etc.) prevents high coupling between unrelated domains and allows isolated features updates.

### 2. Strategy & Factory Patterns in Exam Grading

Located in `com.example.exam_system.features.exam_attempt.pattern`:

- `pattern.factory`: Instantiates grading strategies based on question type (multiple choice, reading, listening, fill-in-the-blank).
- `pattern.grading`: Strategy implementations calculating sectional accuracy, time management ratios, and score totals.

### 3. Custom Security & Token Lifecycle

Located in `com.example.exam_system.configuration.security`:

- Custom JWT decoder (`CustomJwtDecoder`) validating signature key and expiration.
- Custom token blacklist repository/store (`CustomJwtBlackListToken`).
- Scheduled background task (`CustomTokenCleanSchedule`) purging expired revoked tokens periodically.

### 4. Global Exception Handling Pattern

Located in `com.example.exam_system.configuration.exception`:

- Centralized exception interception via `@ControllerAdvice` (`GlobalException.java`).
- Domain exceptions thrown as `AppException(ErrorCode)`.
- Standardized API error responses mapping `ErrorCode` enums to HTTP status codes and error messages.

*Document refreshed: 2026-09-18*
