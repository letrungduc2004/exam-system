---
last_mapped_commit: 65a5e72b2ef507f35ce0c1dab2de993f3070ef72
last_mapped_at: 2026-09-18
---
# Technology Stack

**Analysis Date:** 2026-09-18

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
  - Database URL: `jdbc:mysql://localhost:3306/exam_system`
  - Database Credentials: username `root`, DDL auto `update`, batch size `20`
  - JWT Config: `jwt.sign-key`, `jwt.time-expiration` (1h), `jwt.time-refresh` (8h)
  - SePay Payment: `sepay.webhook.api-key`, `sepay.bank-account`, `sepay.bank-code`
  - Cloudinary: `cloudinary.cloud_name`, `cloudinary.api_key`, `cloudinary.api_secret`
  - SMTP Mail: `spring.mail.host=smtp.gmail.com`, `spring.mail.port=587`

*Document refreshed: 2026-09-18*
