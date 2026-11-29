---
last_mapped_commit: 65a5e72b2ef507f35ce0c1dab2de993f3070ef72
last_mapped_at: 2026-09-18
---
# Directory Structure & Layout

**Analysis Date:** 2026-09-18

## Root Directory Organization

```
exam-system/
├── .agents/                 # Agent system skills, workflows, and core tooling
├── .planning/               # GSD project plans, codebase map, state, requirements
├── .idea/                   # IDE project configurations
├── .mvn/                    # Maven wrapper configuration directory
├── src/                     # Application source code and resources
│   ├── main/
│   └── test/
├── AI-SYSTEM.md             # AI contract prompt and JSON structure specification
├── UPDATE.md                # Project release/update history documentation
├── mvnw                     # Unix Maven wrapper executable script
├── mvnw.cmd                 # Windows Maven wrapper cmd script
└── pom.xml                  # Apache Maven project configuration file
```

## Source Directory Breakdown (`src/main/java/com/example/exam_system`)

```
src/main/java/com/example/exam_system/
├── ExamSystemApplication.java           # Application entry point (@SpringBootApplication)
│
├── common/                              # Cross-cutting utilities & models
│   ├── dto/                             # Shared response wrappers (ApiResponse, PageResponse)
│   ├── enums/                           # Global enums (Role, Status, TokenType)
│   ├── rules/                           # Common business rules and constants
│   └── utils/                           # Helper utilities (DateUtils, StringUtils)
│
├── configuration/                       # Global Spring Bean Configurations
│   ├── exception/                       # AppException, ErrorCode, GlobalException handler
│   ├── security/                        # SecurityConfiguration, CustomJwtDecoder, Security filters
│   ├── storage/                         # ConfigCloudinary storage client setup
│   └── validator/                       # Custom annotation validators (PasswordConstrain)
│
└── features/                            # Feature Modules (Domain-based package layout)
    ├── account/                         # Authentication, user accounts, token refresh
    ├── course/                          # Courses, chapters, lessons management
    ├── exam/                            # Exam creation, question bank, section scoring
    ├── exam_attempt/                    # Attempt execution, grading strategy patterns
    ├── flashcard/                       # Flashcards decks and study sessions
    ├── home/                            # Dashboard metrics and public home data
    ├── learning/                        # Learning progress tracking and study goals
    ├── news/                            # Articles, news posts, and user comments
    └── payment/                         # SePay payment webhooks and transactions
```

## Internal Feature Module Standard Layout

Every features package under `com.example.exam_system.features.<feature_name>` follows a predictable structure:

- `controller/`: REST API Endpoints (`<Feature>Controller.java`)
- `dto/`:
  - `request/`: Request payload DTOs (`<Action>Request.java`)
  - `response/`: Response payload DTOs (`<Entity>Response.java`)
- `entity/`: JPA entities mapping to database tables (`<Entity>.java`)
- `mapper/`: MapStruct mapper interfaces (`<Feature>Mapper.java`)
- `repository/`: Spring Data JPA repository interfaces (`<Feature>Repository.java`)
- `service/`: Service interfaces & implementations (`<Feature>Service.java`)

## Resources Directory (`src/main/resources`)

- `application.properties`: Primary environment configuration file containing database credentials, JWT secrets, SePay bank parameters, Cloudinary API keys, and SMTP server details.

*Document refreshed: 2026-09-18*
