package com.example.exam_system.features.flashcard.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.course.dto.request.CreateCourseRequest;
import com.example.exam_system.features.flashcard.dto.request.CreateCardSetRequest;
import com.example.exam_system.features.flashcard.dto.response.CardItemResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetResponse;
import com.example.exam_system.features.flashcard.service.FlashCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class FlashCardController {
    private final FlashCardService flashcardService;

    @GetMapping("/card")
    public APIResponse<List<CardSetResponse>> createCard(
            @RequestParam(name = "type", required = false) String type) {
        APIResponse<List<CardSetResponse>> response = APIResponse.<List<CardSetResponse>>builder()
                .code(1000)
                .message("Danh sách bộ thẻ")
                .data(flashcardService.getCardSet(type))
                .build();
        return response;
    }

    @GetMapping("/card-item/{publicCardSetId}")
    public APIResponse<List<CardItemResponse>> cardTest(
            @PathVariable(name = "publicCardSetId") UUID publicCardSetId) {
        APIResponse<List<CardItemResponse>> response = APIResponse.<List<CardItemResponse>>builder()
                .code(1000)
                .data(flashcardService.getCardItem(publicCardSetId))
                .build();
        return response;
    }

    @PostMapping("/card-set")
    public APIResponse<Void> createCard(@RequestBody CreateCardSetRequest request) {
        flashcardService.createCard(request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Tạo danh sách bộ thẻ thành công")
                .build();
        return response;
    }

}
