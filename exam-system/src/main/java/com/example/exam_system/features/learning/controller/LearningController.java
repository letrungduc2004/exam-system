package com.example.exam_system.features.learning.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.learning.dto.request.GrammarRequest;
import com.example.exam_system.features.learning.dto.request.KanjiRequest;
import com.example.exam_system.features.learning.dto.request.VocabularyRequest;
import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.dto.response.VocabularyResponse;
import com.example.exam_system.features.learning.service.LearningService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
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

    @PostMapping("/grammar")
    public APIResponse<GrammarResponse> createGrammar(@RequestBody @Valid GrammarRequest request) {
        APIResponse<GrammarResponse> response = APIResponse.<GrammarResponse>builder()
                .code(1000)
                .message("Tạo ngữ pháp thành công")
                .data(learningService.createGrammar(request))
                .build();
        return response;
    }

    @PutMapping("/grammar/{publicGrammarId}")
    public APIResponse<GrammarResponse> updateGrammar(@PathVariable(name = "publicGrammarId") UUID publicGrammarId,
                                                      @RequestBody @Valid GrammarRequest request) {
        APIResponse<GrammarResponse> response = APIResponse.<GrammarResponse>builder()
                .code(1000)
                .message("Cập nhật ngữ pháp thành công")
                .data(learningService.updateGrammar(publicGrammarId, request))
                .build();
        return response;
    }

    @DeleteMapping("/grammar/{publicGrammarId}")
    public APIResponse<Void> deleteGrammar(@PathVariable(name = "publicGrammarId") UUID publicGrammarId) {
        learningService.deleteGrammar(publicGrammarId);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Xóa ngữ pháp thành công")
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

    @PostMapping("/kanji")
    public APIResponse<KanjiResponse> createKanji(@RequestBody @Valid KanjiRequest request) {
        APIResponse<KanjiResponse> response = APIResponse.<KanjiResponse>builder()
                .code(1000)
                .message("Tạo Hán tự (Kanji) thành công")
                .data(learningService.createKanji(request))
                .build();
        return response;
    }

    @PutMapping("/kanji/{publicKanjiId}")
    public APIResponse<KanjiResponse> updateKanji(@PathVariable(name = "publicKanjiId") UUID publicKanjiId,
                                                  @RequestBody @Valid KanjiRequest request) {
        APIResponse<KanjiResponse> response = APIResponse.<KanjiResponse>builder()
                .code(1000)
                .message("Cập nhật Hán tự (Kanji) thành công")
                .data(learningService.updateKanji(publicKanjiId, request))
                .build();
        return response;
    }

    @DeleteMapping("/kanji/{publicKanjiId}")
    public APIResponse<Void> deleteKanji(@PathVariable(name = "publicKanjiId") UUID publicKanjiId) {
        learningService.deleteKanji(publicKanjiId);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Xóa Hán tự (Kanji) thành công")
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

    @PostMapping("/vocabulary")
    public APIResponse<VocabularyResponse> createVocabulary(@RequestBody @Valid VocabularyRequest request) {
        APIResponse<VocabularyResponse> response = APIResponse.<VocabularyResponse>builder()
                .code(1000)
                .message("Tạo từ vựng thành công")
                .data(learningService.createVocabulary(request))
                .build();
        return response;
    }

    @PutMapping("/vocabulary/{publicVocabularyId}")
    public APIResponse<VocabularyResponse> updateVocabulary(@PathVariable(name = "publicVocabularyId") UUID publicVocabularyId,
                                                            @RequestBody @Valid VocabularyRequest request) {
        APIResponse<VocabularyResponse> response = APIResponse.<VocabularyResponse>builder()
                .code(1000)
                .message("Cập nhật từ vựng thành công")
                .data(learningService.updateVocabulary(publicVocabularyId, request))
                .build();
        return response;
    }

    @DeleteMapping("/vocabulary/{publicVocabularyId}")
    public APIResponse<Void> deleteVocabulary(@PathVariable(name = "publicVocabularyId") UUID publicVocabularyId) {
        learningService.deleteVocabulary(publicVocabularyId);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Xóa từ vựng thành công")
                .build();
        return response;
    }
}
