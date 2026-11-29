---
last_mapped_commit: 65a5e72b2ef507f35ce0c1dab2de993f3070ef72
last_mapped_at: 2026-09-18
---
# Coding Conventions & Development Guidelines

**Analysis Date:** 2026-09-18

## Coding Standards & Style

### 1. Class & Package Naming

- **Packages:** Lowercase single-word or snake_case for features packages (`com.example.exam_system.features.exam_attempt`).
- **Classes:** PascalCase nouns matching responsibility (`NewsController`, `SecurityConfiguration`, `CustomJwtDecoder`).
- **Interfaces:** PascalCase (`NewsRepository`, `GrammarRepository`).
- **DTOs:** Suffix with `Request` or `Response` (`NewsDetailResponse`, `GrammarResponse`).

### 2. Annotation & Boilerplate Management (Lombok)

- Use Lombok annotations to reduce boilerplate across DTOs and Entities:
  - `@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`
  - `@FieldDefaults(level = AccessLevel.PRIVATE)` for field visibility encapsulation.
  - Constructor injection for Spring components using `@RequiredArgsConstructor`.

### 3. Object Mapping (MapStruct)

- Use MapStruct for DTO <-> Entity transformations:
  - `@Mapper(componentModel = "spring")`
  - Avoid manual field copying getters/setters in service classes when mapper methods can handle transformations.

## Layer-Specific Architectural Rules

### 1. Service Layer Rules

- **Concrete Class Only:** Create only one single `@Service` concrete class per features module. Do NOT create service interfaces or `Impl` classes.
- **Traditional For Loops:** Do NOT use Stream API (`.stream()`, `.map()`, `.collect()`) in service methods. Always write traditional `for` loops for list iterations and transformations.

### 2. Controller Conventions

- **Explicit APIResponse Variable Return:** REST Controllers must declare, build, and return `APIResponse<T>` explicitly using variable builder syntax (no inline short returns):
  ```java
  APIResponse<T> response = APIResponse.<T>builder()
          .code(1000)
          .message("...")
          .data(...)
          .build();
  return response;
  ```
- **Validation & Verbs:** Annotate REST Controllers with `@RestController` and `@RequestMapping("/<features>")`. Validate request payloads using `@Valid` on `@RequestBody` parameters.

### 3. Repository Layer Rules

- **DTO Projection vs JPA Query Methods:**
  - **DTO Projection:** Use DTO Projection for queries returning complex fields (>= 7 returning fields).
  - **JPA Query Methods:** Use JPA Query Methods for simple queries (< 7 returning fields).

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
