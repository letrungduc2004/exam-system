# Exam System - Learning Feature

## What This Is

REST API endpoints for the Learning feature of the Exam System backend. Exposes endpoints to retrieve Japanese language learning data (Grammar, Kanji, and Vocabulary) for client consumption.

## Core Value

Provide clean, fast, and structured REST APIs to fetch Grammar, Kanji, and Vocabulary data formatted according to `com.example.exam_system.features.learning.dto.response` DTO specifications.

## Requirements

### Validated

- ✓ Existing Spring Boot 4.0.5 modular feature architecture — existing
- ✓ Existing Learning entities (`Grammar`, `Kanji`, `Vocabulary`, `CompoundWord`) — existing
- ✓ Existing Learning response DTOs (`GrammarResponse`, `KanjiResponse`, `VocabularyResponse`, `CompoundWordResponse`) — existing

### Active

- [ ] **LEARN-01**: Implement REST API endpoint to retrieve Grammar learning items returning `GrammarResponse`.
- [ ] **LEARN-02**: Implement REST API endpoint to retrieve Kanji learning items returning `KanjiResponse`.
- [ ] **LEARN-03**: Implement REST API endpoint to retrieve Vocabulary learning items returning `VocabularyResponse`.

### Out of Scope

- Audio/speech file generation for vocabulary items — future enhancement
- Real-time interactive flashcard review sessions — managed by `flashcard` feature module

## Context

- Feature package location: `com.example.exam_system.features.learning`
- Existing Entities & DTOs are defined, but Repository, Service, Mapper, and Controller classes need to be constructed and wired.

## Constraints

- **Architecture**: Must strictly follow existing package conventions (`features/learning/controller`, `service`, `repository`, `mapper`, `dto/response`).
- **Response Format**: All controller endpoints must return generic `ApiResponse<T>` wrapper.

## Key Decisions

| Decision | Rationale | Outcome |
|----------|-----------|---------|
| Implement 3 distinct REST endpoints for Grammar, Kanji, Vocabulary | Follows modular learning domain separation matching response DTOs | — Pending |

## Evolution

This document evolves at phase transitions and milestone boundaries.

---
*Last updated: 2026-09-18 after project initialization*
