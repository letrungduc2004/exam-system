---
last_mapped_commit: 65a5e72b2ef507f35ce0c1dab2de993f3070ef72
last_mapped_at: 2026-09-18
---
# Coding Conventions & Development Guidelines

**Analysis Date:** 2026-09-18

## Coding Standards & Style

### 1. Class & Package Naming

- **Packages:** Lowercase single-word or snake_case for feature packages (`com.example.exam_system.features.exam_attempt`).
- **Classes:** PascalCase nouns matching responsibility (`NewsController`, `SecurityConfiguration`, `CustomJwtDecoder`).
- **Interfaces:** PascalCase (`NewsRepository`, `ExamService`).
- **DTOs:** Suffix with `Request` or `Response` (`NewsDetailResponse`, `CreateCourseRequest`).

### 2. Annotation & Boilerplate Management (Lombok)

- Use Lombok annotations to reduce boilerplate across DTOs and Entities:
  - `@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`
  - `@FieldDefaults(level = AccessLevel.PRIVATE)` for field visibility encapsulation.
  - Constructor injection for Spring components using `@RequiredArgsConstructor`.

### 3. Object Mapping (MapStruct)

- Use MapStruct for DTO <-> Entity transformations:
  - `@Mapper(componentModel = "spring")`
  - Avoid manual field copying getters/setters in service classes when mapper methods can handle transformations.

## API & Response Conventions

### 1. Standard API Response Structure

All REST controllers wrap response bodies in a generic `ApiResponse<T>` wrapper:

```json
{
  "code": 1000,
  "message": "Success",
  "result": { ... }
}
```

### 2. RESTful Controller Guidelines

- Annotate REST Controllers with `@RestController` and `@RequestMapping("/api/v1/<feature>")`.
- Validate incoming request payloads using `@Valid` on `@RequestBody` parameters.
- Use explicit HTTP verb annotations (`@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`).

## Error Handling & Exception Management

### 1. Centralized Global Exception Handler

- Maintained in `src/main/java/com/example/exam_system/configuration/exception/GlobalException.java` using `@ControllerAdvice`.
- Catches unhandled runtime exceptions, validation errors (`MethodArgumentNotValidException`), and custom application exceptions.

### 2. Custom Application Exceptions (`AppException`)

- Application code throws `AppException` passing an `ErrorCode` enum:

```java
throw new AppException(ErrorCode.NEWS_NOT_FOUND);
```

### 3. ErrorCode Enum Registry

- Centralized in `com.example.exam_system.configuration.exception.ErrorCode`:
  - Contains error code integer, HTTP status code (`HttpStatus`), and user-friendly error message.

*Document refreshed: 2026-09-18*
