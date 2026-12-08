package com.example.exam_system.features.learning.service;

import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.learning.dto.request.CompoundWordRequest;
import com.example.exam_system.features.learning.dto.request.GrammarRequest;
import com.example.exam_system.features.learning.dto.request.KanjiRequest;
import com.example.exam_system.features.learning.dto.request.VocabularyRequest;
import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.dto.response.VocabularyResponse;
import com.example.exam_system.features.learning.entity.CompoundWord;
import com.example.exam_system.features.learning.entity.Grammar;
import com.example.exam_system.features.learning.entity.Kanji;
import com.example.exam_system.features.learning.entity.Vocabulary;
import com.example.exam_system.features.learning.mapper.CompoundWordMapper;
import com.example.exam_system.features.learning.mapper.GrammarMapper;
import com.example.exam_system.features.learning.mapper.KanjiMapper;
import com.example.exam_system.features.learning.mapper.VocabularyMapper;
import com.example.exam_system.features.learning.repository.GrammarRepository;
import com.example.exam_system.features.learning.repository.KanjiRepository;
import com.example.exam_system.features.learning.repository.VocabularyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
    private final CompoundWordMapper compoundWordMapper;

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

    // ================= GRAMMAR =================
    @Transactional
    @PreAuthorize("hasAuthority('LEARNING_CREATE')")
    public GrammarResponse createGrammar(GrammarRequest request) {
        Grammar grammar = grammarMapper.toGrammar(request);
        grammar = grammarRepository.save(grammar);
        return grammarMapper.toGrammarResponse(grammar);
    }

    @Transactional
    @PreAuthorize("hasAuthority('LEARNING_UPDATE')")
    public GrammarResponse updateGrammar(UUID publicGrammarId, GrammarRequest request) {
        Grammar grammar = grammarRepository.findByPublicId(publicGrammarId)
                .orElseThrow(() -> new AppException(ErrorCode.GRAMMAR_NOT_FOUND));
        grammarMapper.toUpdateGrammar(grammar, request);
        grammar = grammarRepository.save(grammar);
        return grammarMapper.toGrammarResponse(grammar);
    }

    @Transactional
    @PreAuthorize("hasAuthority('LEARNING_DELETE')")
    public void deleteGrammar(UUID publicGrammarId) {
        Grammar grammar = grammarRepository.findByPublicId(publicGrammarId)
                .orElseThrow(() -> new AppException(ErrorCode.GRAMMAR_NOT_FOUND));
        grammarRepository.delete(grammar);
    }

    // ================= KANJI =================
    @Transactional
    @PreAuthorize("hasAuthority('LEARNING_CREATE')")
    public KanjiResponse createKanji(KanjiRequest request) {
        Kanji kanji = kanjiMapper.toKanji(request);
        addCompoundWords(kanji, request.getWords());
        kanji = kanjiRepository.save(kanji);
        return kanjiMapper.toKanjiResponse(kanji);
    }

    @Transactional
    @PreAuthorize("hasAuthority('LEARNING_UPDATE')")
    public KanjiResponse updateKanji(UUID publicKanjiId, KanjiRequest request) {
        Kanji kanji = kanjiRepository.findByPublicId(publicKanjiId)
                .orElseThrow(() -> new AppException(ErrorCode.KANJI_NOT_FOUND));
        kanjiMapper.toUpdateKanji(kanji, request);

        // Thay toàn bộ danh sách từ ghép; orphanRemoval sẽ xóa các từ cũ
        kanji.getWords().clear();
        addCompoundWords(kanji, request.getWords());

        kanji = kanjiRepository.save(kanji);
        return kanjiMapper.toKanjiResponse(kanji);
    }

    @Transactional
    @PreAuthorize("hasAuthority('LEARNING_DELETE')")
    public void deleteKanji(UUID publicKanjiId) {
        Kanji kanji = kanjiRepository.findByPublicId(publicKanjiId)
                .orElseThrow(() -> new AppException(ErrorCode.KANJI_NOT_FOUND));
        // Xóa các từ ghép đi kèm trước (orphanRemoval), sau đó xóa kanji
        kanji.getWords().clear();
        kanjiRepository.delete(kanji);
    }

    private void addCompoundWords(Kanji kanji, List<CompoundWordRequest> wordRequests) {
        if (wordRequests == null) {
            return;
        }
        for (CompoundWordRequest wordRequest : wordRequests) {
            CompoundWord word = compoundWordMapper.toCompoundWord(wordRequest);
            word.setRootKanji(kanji);
            kanji.getWords().add(word);
        }
    }

    // ================= VOCABULARY =================
    @Transactional
    @PreAuthorize("hasAuthority('LEARNING_CREATE')")
    public VocabularyResponse createVocabulary(VocabularyRequest request) {
        Vocabulary vocabulary = vocabularyMapper.toVocabulary(request);
        vocabulary = vocabularyRepository.save(vocabulary);
        return vocabularyMapper.toVocabularyResponse(vocabulary);
    }

    @Transactional
    @PreAuthorize("hasAuthority('LEARNING_UPDATE')")
    public VocabularyResponse updateVocabulary(UUID publicVocabularyId, VocabularyRequest request) {
        Vocabulary vocabulary = vocabularyRepository.findByPublicId(publicVocabularyId)
                .orElseThrow(() -> new AppException(ErrorCode.VOCABULARY_NOT_FOUND));
        vocabularyMapper.toUpdateVocabulary(vocabulary, request);
        vocabulary = vocabularyRepository.save(vocabulary);
        return vocabularyMapper.toVocabularyResponse(vocabulary);
    }

    @Transactional
    @PreAuthorize("hasAuthority('LEARNING_DELETE')")
    public void deleteVocabulary(UUID publicVocabularyId) {
        Vocabulary vocabulary = vocabularyRepository.findByPublicId(publicVocabularyId)
                .orElseThrow(() -> new AppException(ErrorCode.VOCABULARY_NOT_FOUND));
        vocabularyRepository.delete(vocabulary);
    }
}
