package com.example.exam_system.features.learning.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.dto.response.VocabularyResponse;
import com.example.exam_system.features.learning.service.LearningService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/learning")
@RequiredArgsConstructor
public class LearningController {

    private final LearningService learningService;

    @GetMapping("/grammar")
    public APIResponse<List<GrammarResponse>> getGrammar() {
        return APIResponse.<List<GrammarResponse>>builder()
                .code(1000)
                .message("Danh sách ngữ pháp")
                .data(learningService.getAllGrammar())
                .build();
    }

    @GetMapping("/kanji")
    public APIResponse<List<KanjiResponse>> getKanji() {
        return APIResponse.<List<KanjiResponse>>builder()
                .code(1000)
                .message("Danh sách Hán tự (Kanji)")
                .data(learningService.getAllKanji())
                .build();
    }

    @GetMapping("/vocabulary")
    public APIResponse<List<VocabularyResponse>> getVocabulary() {
        return APIResponse.<List<VocabularyResponse>>builder()
                .code(1000)
                .message("Danh sách từ vựng")
                .data(learningService.getAllVocabulary())
                .build();
    }
}
