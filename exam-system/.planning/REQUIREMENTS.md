# Requirements Specification

## v1 Requirements

### Learning APIs

- [x] **LEARN-01**: User can fetch Grammar data via REST API endpoint returning `GrammarResponse` list filtered by `level` (default `"N5"`).
- [x] **LEARN-02**: User can fetch Kanji data via REST API endpoint returning `KanjiResponse` list (with `List<CompoundWordResponse> wordResponse`) filtered by `level` (default `"N5"`).
- [x] **LEARN-03**: User can fetch Vocabulary data via REST API endpoint returning `VocabularyResponse` list filtered by `level` (default `"N5"`).

## Deferred / v2 Requirements

- **LEARN-04**: Advanced search and multi-field pagination parameters for Grammar, Kanji, and Vocabulary list endpoints.

## Out of Scope

- Audio pronunciation streaming service — handled externally or deferred to future audio features.

## Traceability

| Requirement ID | Phase | Plan | Status |
|----------------|-------|------|--------|
| LEARN-01 | Phase 1 | 01-01-PLAN.md | Completed |
| LEARN-02 | Phase 1 | 01-01-PLAN.md | Completed |
| LEARN-03 | Phase 1 | 01-01-PLAN.md | Completed |
