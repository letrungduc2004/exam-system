package com.example.exam_system.features.learning.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.dto.response.VocabularyResponse;
import com.example.exam_system.features.learning.service.LearningService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/learning")
@RequiredArgsConstructor
public class LearningController {

    private final LearningService learningService;

    @GetMapping("/grammar")
    public APIResponse<List<GrammarResponse>> getGrammar(@RequestParam(defaultValue = "N5") String level) {
        APIResponse<List<GrammarResponse>> response = APIResponse.<List<GrammarResponse>>builder()
                .code(1000)
                .message("Danh sách ngữ pháp")
                .data(learningService.getGrammar(level))
                .build();
        return response;
    }

    @GetMapping("/kanji")
    public APIResponse<List<KanjiResponse>> getKanji(@RequestParam(defaultValue = "N5") String level) {
        APIResponse<List<KanjiResponse>> response = APIResponse.<List<KanjiResponse>>builder()
                .code(1000)
                .message("Danh sách Hán tự (Kanji)")
                .data(learningService.getKanji(level))
                .build();
        return response;
    }

    @GetMapping("/vocabulary")
    public APIResponse<List<VocabularyResponse>> getVocabulary(@RequestParam(defaultValue = "N5") String level) {
        APIResponse<List<VocabularyResponse>> response = APIResponse.<List<VocabularyResponse>>builder()
                .code(1000)
                .message("Danh sách từ vựng")
                .data(learningService.getVocabulary(level))
                .build();
        return response;
    }
}
