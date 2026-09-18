package com.example.exam_system.features.learning.service;

import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.dto.response.VocabularyResponse;

import java.util.List;

public interface LearningService {
    List<GrammarResponse> getAllGrammar();
    List<KanjiResponse> getAllKanji();
    List<VocabularyResponse> getAllVocabulary();
}
