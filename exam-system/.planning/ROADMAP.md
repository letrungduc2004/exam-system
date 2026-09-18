# Project Roadmap

## Phases

### Phase 1: Learning Feature REST APIs
**Goal:** Implement repositories, mappers, services, and controller REST endpoints for Grammar, Kanji, and Vocabulary data.
**Mode:** mvp
**Requirements:** LEARN-01, LEARN-02, LEARN-03
**Success Criteria:**
1. GET `/api/v1/learning/grammar` (or equivalent endpoint) returns `GrammarResponse` payloads wrapped in `ApiResponse`.
2. GET `/api/v1/learning/kanji` (or equivalent endpoint) returns `KanjiResponse` payloads wrapped in `ApiResponse`.
3. GET `/api/v1/learning/vocabulary` (or equivalent endpoint) returns `VocabularyResponse` payloads wrapped in `ApiResponse`.

## Phase Details

### Phase 1: Learning Feature REST APIs
- **Goal:** Expose 3 REST APIs to fetch Japanese language learning items (Grammar, Kanji, Vocabulary) in `com.example.exam_system.features.learning`.
- **Requirements:** LEARN-01, LEARN-02, LEARN-03
- **Success Criteria:**
  1. `LearningController` exposed with endpoints for grammar, kanji, and vocabulary.
  2. MapStruct mappers (`GrammarMapper`, `KanjiMapper`, `VocabularyMapper`) correctly transform Entities to Response DTOs.
  3. Services and Repositories handle database queries smoothly.
