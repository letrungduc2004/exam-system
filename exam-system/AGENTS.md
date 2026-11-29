<!-- GSD:project-start source:PROJECT.md -->

## Project

**Exam System - Learning Feature**

REST API endpoints for the Learning features of the Exam System backend. Exposes endpoints to retrieve Japanese language learning data (Grammar, Kanji, and Vocabulary) filtered by level (default `N5`) for client consumption.

**Core Value:** Provide clean, fast, and structured REST APIs to fetch Grammar, Kanji, and Vocabulary data formatted according to `com.example.exam_system.features.learning.dto.response` DTO specifications.

### Constraints

- **Architecture**: Must strictly follow existing package conventions (`features/learning/controller`, `service`, `repository`, `mapper`, `dto/response`).
- **Response Format**: All controller endpoints must return generic `APIResponse<T>` wrapper initialized via explicit `builder().code(1000).message(...).data(...).build()` variable return.
- **Service Design**: Single concrete `@Service` class `LearningService` without interface/impl split, using traditional `for` loops instead of Stream API.
- **Level Parameter**: Endpoints default level filter parameter to `N5` (`@RequestParam(defaultValue = "N5") String level`).

<!-- GSD:project-end -->

<!-- GSD:stack-start source:codebase/STACK.md -->

## Technology Stack

## Core Technologies & Runtimes

- **Language:** Java 17 (`pom.xml`)
- **Framework:** Spring Boot `4.0.5` (`pom.xml`)
- **Build System:** Apache Maven (`pom.xml`, `mvnw`, `mvnw.cmd`)
- **Application Type:** RESTful Web Application API Service

## Key Frameworks & Dependencies

### Web & REST API

- `org.springframework.boot:spring-boot-starter-web`: Core Spring MVC framework for HTTP REST controllers.
- `org.springframework.boot:spring-boot-starter-validation`: Jakarta Bean Validation integration (`@Valid`, `@NotNull`, `@NotBlank`, etc.).

### Data & Persistence

- `org.springframework.boot:spring-boot-starter-data-jpa`: Spring Data JPA with Hibernate ORM (`spring.jpa.open-in-view=false`).
- `com.mysql:mysql-connector-j`: MySQL JDBC driver for database connectivity (`application.properties`).

### Security & Authentication

- `org.springframework.boot:spring-boot-starter-oauth2-resource-server`: Security starter used for JWT resource server verification (`com.example.exam_system.configuration.security`).
- Custom JWT Security layer (`CustomJwtDecoder`, `CustomJwtBlackListToken`, `CustomAuthenticationEntryPoint`, `CustomAccessDeniedHandler`).

### Code Generation & Mapping

- `org.projectlombok:lombok:1.18.32`: Annotation-based boilerplate code generation (`@Getter`, `@Setter`, `@Builder`, `@RequiredArgsConstructor`).
- `org.mapstruct:mapstruct:1.6.3`: Type-safe bean mapping between entity and DTO classes.
- `org.projectlombok:lombok-mapstruct-binding:0.2.0`: Annotation processor binding for Lombok + MapStruct compatibility.

### External Integrations & Services

- `com.cloudinary:cloudinary-http5:2.0.0`: Cloudinary Java SDK for media file upload and image management (`ConfigCloudinary.java`).
- `org.springframework.boot:spring-boot-starter-mail`: JavaMailSender implementation for email notifications via Gmail SMTP (`application.properties`).

## Configuration & Environment Variables

- `src/main/resources/application.properties`: Primary application configuration.

<!-- GSD:stack-end -->

<!-- GSD:conventions-start source:CONVENTIONS.md -->

## Conventions

## Coding Standards & Style

### 1. Class & Package Naming

- **Packages:** Lowercase single-word or snake_case for features packages (`com.example.exam_system.features.exam_attempt`).
- **Classes:** PascalCase nouns matching responsibility (`NewsController`, `SecurityConfiguration`, `CustomJwtDecoder`).
- **Interfaces:** PascalCase (`NewsRepository`, `GrammarRepository`).
- **DTOs:** Suffix with `Request` or `Response` (`NewsDetailResponse`, `GrammarResponse`).

### 2. Annotation & Boilerplate Management (Lombok)

- Use Lombok annotations to reduce boilerplate across DTOs and Entities:

### 3. Object Mapping (MapStruct)

- Use MapStruct for DTO <-> Entity transformations:

## Layer-Specific Architectural Rules

### 1. Service Layer Rules

- **Concrete Class Only:** Create only one single `@Service` concrete class per features module. Do NOT create service interfaces or `Impl` classes.
- **Traditional For Loops:** Do NOT use Stream API (`.stream()`, `.map()`, `.collect()`) in service methods. Always write traditional `for` loops for list iterations and transformations.

### 2. Controller Conventions

- **Explicit APIResponse Variable Return:** REST Controllers must declare, build, and return `APIResponse<T>` explicitly using variable builder syntax (no inline short returns):
- **Validation & Verbs:** Annotate REST Controllers with `@RestController` and `@RequestMapping("/<features>")`. Validate request payloads using `@Valid` on `@RequestBody` parameters.

### 3. Repository Layer Rules

- **DTO Projection vs JPA Query Methods:**

## Error Handling & Exception Management

### 1. Centralized Global Exception Handler

- Maintained in `src/main/java/com/example/exam_system/configuration/exception/GlobalException.java` using `@ControllerAdvice`.
- Catches unhandled runtime exceptions, validation errors (`MethodArgumentNotValidException`), and custom application exceptions.

### 2. Custom Application Exceptions (`AppException`)

- Application code throws `AppException` passing an `ErrorCode` enum:

### 3. ErrorCode Enum Registry

- Centralized in `com.example.exam_system.configuration.exception.ErrorCode`:

<!-- GSD:conventions-end -->

<!-- GSD:architecture-start source:ARCHITECTURE.md -->

## Architecture

## Architectural Overview

```

```

## Module Layers within Features

## Key Design Patterns & Software Design

### 1. Feature Modularization

### 2. Strategy & Factory Patterns in Exam Grading

- `pattern.factory`: Instantiates grading strategies based on question type (multiple choice, reading, listening, fill-in-the-blank).
- `pattern.grading`: Strategy implementations calculating sectional accuracy, time management ratios, and score totals.

### 3. Custom Security & Token Lifecycle

- Custom JWT decoder (`CustomJwtDecoder`) validating signature key and expiration.
- Custom token blacklist repository/store (`CustomJwtBlackListToken`).
- Scheduled background task (`CustomTokenCleanSchedule`) purging expired revoked tokens periodically.

### 4. Global Exception Handling Pattern

- Centralized exception interception via `@ControllerAdvice` (`GlobalException.java`).
- Domain exceptions thrown as `AppException(ErrorCode)`.
- Standardized API error responses mapping `ErrorCode` enums to HTTP status codes and error messages.

<!-- GSD:architecture-end -->

<!-- GSD:skills-start source:skills/ -->

## Project Skills

No project skills found. Add skills to any of: `.agents/skills/`, `.agents/skills/`, `.cursor/skills/`, `.github/skills/`, or `.codex/skills/` with a `SKILL.md` index file.
<!-- GSD:skills-end -->

<!-- GSD:workflow-start source:GSD defaults -->

## GSD Workflow Enforcement

Before using Edit, Write, or other file-changing tools, start work through a GSD command so planning artifacts and execution context stay in sync.

Use these entry points:

- `/gsd-quick` for small fixes, doc updates, and ad-hoc tasks
- `/gsd-debug` for investigation and bug fixing
- `/gsd-execute-phase` for planned phase work

Do not make direct repo edits outside a GSD workflow unless the user explicitly asks to bypass it.
<!-- GSD:workflow-end -->

<!-- GSD:profile-start -->

## Developer Profile

> Profile not yet configured. Run `/gsd-profile-user` to generate your developer profile.
> This section is managed by `generate-claude-profile` -- do not edit manually.
<!-- GSD:profile-end -->
