# Exam System - Learning Feature

## What This Is

REST API endpoints for the Learning features of the Exam System backend. Exposes endpoints to retrieve Japanese language learning data (Grammar, Kanji, and Vocabulary) filtered by level (default `N5`) for client consumption.

## Core Value

Provide clean, fast, and structured REST APIs to fetch Grammar, Kanji, and Vocabulary data formatted according to `com.example.exam_system.features.learning.dto.response` DTO specifications.

## Requirements

### Validated

- ✓ Existing Spring Boot 4.0.5 modular features architecture — existing
- ✓ Existing Learning entities (`Grammar`, `Kanji`, `Vocabulary`, `CompoundWord`) — existing
- ✓ Existing Learning response DTOs (`GrammarResponse`, `KanjiResponse`, `VocabularyResponse`, `CompoundWordResponse`) — existing
- ✓ **LEARN-01**: Implement REST API endpoint GET `/learning/grammar` returning `GrammarResponse` filtered by level (default `N5`) — Phase 1
- ✓ **LEARN-02**: Implement REST API endpoint GET `/learning/kanji` returning `KanjiResponse` (with `List<CompoundWordResponse> wordResponse`) filtered by level (default `N5`) — Phase 1
- ✓ **LEARN-03**: Implement REST API endpoint GET `/learning/vocabulary` returning `VocabularyResponse` filtered by level (default `N5`) — Phase 1

### Active

(None — Phase 1 completed)

### Out of Scope

- Audio/speech file generation for vocabulary items — future enhancement
- Real-time interactive flashcard review sessions — managed by `flashcard` features module

## Context

- Feature package location: `com.example.exam_system.features.learning`
- Integrated single `LearningService` class, JPA Repositories with `findByLevel(level)`, MapStruct Mappers, and `LearningController`.

## Constraints

- **Architecture**: Must strictly follow existing package conventions (`features/learning/controller`, `service`, `repository`, `mapper`, `dto/response`).
- **Response Format**: All controller endpoints must return generic `APIResponse<T>` wrapper initialized via explicit `builder().code(1000).message(...).data(...).build()` variable return.
- **Service Design**: Single concrete `@Service` class `LearningService` without interface/impl split, using traditional `for` loops instead of Stream API.
- **Level Parameter**: Endpoints default level filter parameter to `N5` (`@RequestParam(defaultValue = "N5") String level`).

## Key Decisions

| Decision | Rationale | Outcome |
|----------|-----------|---------|
| Implement 3 distinct REST endpoints for Grammar, Kanji, Vocabulary | Follows modular learning domain separation matching response DTOs | ✓ Good |
| Single `LearningService` concrete class (no interface/impl) | Simplifies service architecture for learning features | ✓ Good |
| Traditional `for` loops in service methods | Explicit iteration avoiding Stream API overhead | ✓ Good |
| Default `N5` level filter parameter in controller & JPA repositories | Provides sensible default dataset query while allowing custom user filters | ✓ Good |
| `KanjiResponse` has `List<CompoundWordResponse> wordResponse` | Allows returning all compound words associated with a Kanji character | ✓ Good |

## Evolution

This document evolves at phase transitions and milestone boundaries.

---
*Last updated: 2026-09-18 after Phase 1 completion and refactoring*
