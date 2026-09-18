package com.example.exam_system.features.learning.service;

import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.dto.response.VocabularyResponse;
import com.example.exam_system.features.learning.entity.Grammar;
import com.example.exam_system.features.learning.entity.Kanji;
import com.example.exam_system.features.learning.entity.Vocabulary;
import com.example.exam_system.features.learning.mapper.GrammarMapper;
import com.example.exam_system.features.learning.mapper.KanjiMapper;
import com.example.exam_system.features.learning.mapper.VocabularyMapper;
import com.example.exam_system.features.learning.repository.GrammarRepository;
import com.example.exam_system.features.learning.repository.KanjiRepository;
import com.example.exam_system.features.learning.repository.VocabularyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LearningService {

    private final GrammarRepository grammarRepository;
    private final KanjiRepository kanjiRepository;
    private final VocabularyRepository vocabularyRepository;

    private final GrammarMapper grammarMapper;
    private final KanjiMapper kanjiMapper;
    private final VocabularyMapper vocabularyMapper;

    public List<GrammarResponse> getGrammar(String level) {
        List<Grammar> grammars = grammarRepository.findByLevel(level);
        List<GrammarResponse> responses = new ArrayList<>();
        for (Grammar grammar : grammars) {
            responses.add(grammarMapper.toGrammarResponse(grammar));
        }
        return responses;
    }

    public List<KanjiResponse> getKanji(String level) {
        List<Kanji> kanjis = kanjiRepository.findByLevel(level);
        List<KanjiResponse> responses = new ArrayList<>();
        for (Kanji kanji : kanjis) {
            responses.add(kanjiMapper.toKanjiResponse(kanji));
        }
        return responses;
    }

    public List<VocabularyResponse> getVocabulary(String level) {
        List<Vocabulary> vocabularies = vocabularyRepository.findByLevel(level);
        List<VocabularyResponse> responses = new ArrayList<>();
        for (Vocabulary vocabulary : vocabularies) {
            responses.add(vocabularyMapper.toVocabularyResponse(vocabulary));
        }
        return responses;
    }
}
