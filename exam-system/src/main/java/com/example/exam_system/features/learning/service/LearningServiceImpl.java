package com.example.exam_system.features.learning.service;

import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.dto.response.VocabularyResponse;
import com.example.exam_system.features.learning.mapper.GrammarMapper;
import com.example.exam_system.features.learning.mapper.KanjiMapper;
import com.example.exam_system.features.learning.mapper.VocabularyMapper;
import com.example.exam_system.features.learning.repository.GrammarRepository;
import com.example.exam_system.features.learning.repository.KanjiRepository;
import com.example.exam_system.features.learning.repository.VocabularyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LearningServiceImpl implements LearningService {

    private final GrammarRepository grammarRepository;
    private final KanjiRepository kanjiRepository;
    private final VocabularyRepository vocabularyRepository;

    private final GrammarMapper grammarMapper;
    private final KanjiMapper kanjiMapper;
    private final VocabularyMapper vocabularyMapper;

    @Override
    public List<GrammarResponse> getAllGrammar() {
        return grammarRepository.findAll().stream()
                .map(grammarMapper::toGrammarResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<KanjiResponse> getAllKanji() {
        return kanjiRepository.findAll().stream()
                .map(kanjiMapper::toKanjiResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<VocabularyResponse> getAllVocabulary() {
        return vocabularyRepository.findAll().stream()
                .map(vocabularyMapper::toVocabularyResponse)
                .collect(Collectors.toList());
    }
}
