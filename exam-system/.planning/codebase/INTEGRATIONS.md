---
last_mapped_commit: 65a5e72b2ef507f35ce0c1dab2de993f3070ef72
last_mapped_at: 2026-09-18
---
# External Integrations

**Analysis Date:** 2026-09-18

## Overview

The `exam-system` backend integrates with external database engines, payment gateways, cloud media storage, email communication services, and AI data contracts.

## Database Integration

- **Engine:** MySQL 8.x
- **Connection Details:** Configured in `src/main/resources/application.properties`
  - URL: `jdbc:mysql://localhost:3306/exam_system`
  - Username: `root`
  - ORM: Hibernate / Spring Data JPA (`spring.jpa.hibernate.ddl-auto=update`)
- **Key Schemas / Entities:**
  - Account & Auth (`src/main/java/com/example/exam_system/features/account/entity`)
  - Course & Lessons (`src/main/java/com/example/exam_system/features/course/entity`)
  - Exams & Questions (`src/main/java/com/example/exam_system/features/exam/entity`)
  - Exam Attempts & Grading (`src/main/java/com/example/exam_system/features/exam_attempt/entity`)
  - Flashcards (`src/main/java/com/example/exam_system/features/flashcard/entity`)
  - Learning Progress (`src/main/java/com/example/exam_system/features/learning/entity`)
  - News & Comments (`src/main/java/com/example/exam_system/features/news/entity`)
  - Payment Transactions (`src/main/java/com/example/exam_system/features/payment/entity`)

## Payment Gateway Integration (SePay)

- **Provider:** SePay (Vietnam Bank Transfer Webhook integration)
- **Configuration:** `application.properties`
  - `sepay.webhook.api-key`: API Key for authenticating incoming payment webhooks
  - `sepay.bank-account`: Target bank account number (`06805689986868`)
  - `sepay.bank-code`: Target bank code (`970422`)
- **Implementation:** `src/main/java/com/example/exam_system/features/payment/`
  - Receives transaction webhooks, verifies bank transfer metadata, and updates user purchase/enrollment state.

## Cloud Storage Integration (Cloudinary)

- **Provider:** Cloudinary Http5 Java SDK
- **Configuration:** `src/main/java/com/example/exam_system/configuration/storage/ConfigCloudinary.java`
  - Credentials populated from `cloudinary.cloud_name`, `cloudinary.api_key`, `cloudinary.api_secret`.
- **Usage:** Handles image upload, storage, and URL retrieval for profile avatars, course materials, news images, and exam attachments.

## Email Notification Service

- **Provider:** SMTP Gmail (`smtp.gmail.com:587` with STARTTLS)
- **Configuration:** `spring.mail.*` properties in `application.properties`
- **Usage:** Account verification, password resets, payment confirmation emails, and system notifications.

## AI Learning System Contract

- **Contract File:** `AI-SYSTEM.md`
- **Role:** 10-year JLPT Teacher persona analyzing JSON student context.
- **Input Data:** Performance metrics (`student_context`, `learning_goal`, `skill_mastery`, `section_performance`, `time_management`).
- **Output Requirements:** Structured evaluation containing 7-day study plan, weak point diagnosis, and top 3 priorities.

*Document refreshed: 2026-09-18*
