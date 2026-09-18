---
last_mapped_commit: 65a5e72b2ef507f35ce0c1dab2de993f3070ef72
last_mapped_at: 2026-09-18
---
# Testing Strategy & Structure

**Analysis Date:** 2026-09-18

## Testing Architecture Overview

- **Test Directory:** `src/test/java/com/example/exam_system/`
- **Frameworks:** JUnit 5 (Jupiter), Spring Boot Starter Test, Mockito framework.
- **Build Integration:** Maven Surefire Plugin executed via `./mvnw test`.

## Test Organization & Directory Mapping

Tests are organized to mirror the package hierarchy of `src/main/java`:

```
src/test/java/com/example/exam_system/
└── features/
    └── payment/
        └── service/
            └── PaymentServiceTest.java
```

## Current Test Coverage & Gaps

### Covered Components

- Payment service processing and webhook calculation verification (`payment/service`).

### Gaps & Needed Coverage

- **Account & Security:** Token generation, JWT validation, password hashing, custom blacklist token filters.
- **Exam & Attempts:** Exam scoring strategies, grading factories, time management ratio calculations.
- **Courses & Flashcards:** CRUD service unit tests, MapStruct mapping verifications.
- **REST Controllers:** Web MVC slice tests (`@WebMvcTest`) for HTTP endpoint contracts and request validation annotations.

## Recommended Testing Patterns

### 1. Service Unit Testing (Mockito)

- Annotate unit tests with `@ExtendWith(MockitoExtension.class)`.
- Mock repository dependencies using `@Mock` and inject into service via `@InjectMocks`.

```java
@ExtendWith(MockitoExtension.class)
class NewsServiceTest {

    @Mock
    private NewsRepository newsRepository;

    @InjectMocks
    private NewsService newsService;

    @Test
    void getNewsById_ShouldReturnNews_WhenExists() {
        // Arrange, Act, Assert pattern
    }
}
```

### 2. Controller Endpoint Integration Testing (`@WebMvcTest`)

- Use `@WebMvcTest(NewsController.class)` and `MockMvc` to verify HTTP status codes, JSON response formatting, and validation error constraints.

*Document refreshed: 2026-09-18*
