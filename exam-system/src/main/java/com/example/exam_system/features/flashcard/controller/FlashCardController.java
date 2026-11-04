package com.example.exam_system.features.flashcard.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.course.dto.request.CreateCourseRequest;
import com.example.exam_system.features.flashcard.dto.request.CardItemRequest;
import com.example.exam_system.features.flashcard.dto.request.CreateCardItemRequest;
import com.example.exam_system.features.flashcard.dto.request.CreateCardSetRequest;
import com.example.exam_system.features.flashcard.dto.request.UpdateCardSetRequest;
import com.example.exam_system.features.flashcard.dto.response.CardItemDetailResponse;
import com.example.exam_system.features.flashcard.dto.response.CardItemResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetDetailResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetInfoResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetResponse;
import com.example.exam_system.features.flashcard.service.FlashCardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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
    public APIResponse<Void> createCard(@Valid @RequestBody CreateCardSetRequest request) {
        flashcardService.createCard(request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Tạo danh sách bộ thẻ thành công")
                .build();
        return response;
    }

    @GetMapping("/card-set")
    public APIResponse<Page<CardSetInfoResponse>> getCardSetInfo(
            @PageableDefault(page = 0, size = 15, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        APIResponse<Page<CardSetInfoResponse>> response = APIResponse.<Page<CardSetInfoResponse>>builder()
                .code(1000)
                .message("Thông tin bộ thẻ")
                .data(flashcardService.getCardSetInfo(pageable))
                .build();
        return response;
    }

    @GetMapping("/card-set/{publicCardSetId}")
    public APIResponse<CardSetDetailResponse> getCardSetDetail(
            @PathVariable(name = "publicCardSetId") UUID publicCardSetId) {
        APIResponse<CardSetDetailResponse> response = APIResponse.<CardSetDetailResponse>builder()
                .code(1000)
                .message("Chi tiết bộ thẻ")
                .data(flashcardService.getCardSetDetail(publicCardSetId))
                .build();
        return response;
    }

    @PutMapping("/card-set")
    public APIResponse<CardSetDetailResponse> updateCardSet(@Valid @RequestBody UpdateCardSetRequest request) {
        APIResponse<CardSetDetailResponse> response = APIResponse.<CardSetDetailResponse>builder()
                .code(1000)
                .message("Cập nhật bộ thẻ thành công")
                .data(flashcardService.updateCardSet(request))
                .build();
        return response;
    }

    @DeleteMapping("/card-set/{publicCardSetId}")
    public APIResponse<Void> deleteCardSet(
            @PathVariable(name = "publicCardSetId") UUID publicCardSetId) {
        flashcardService.deleteCardSet(publicCardSetId);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Xóa bộ thẻ thành công")
                .build();
        return response;
    }

    @PostMapping("/card-set/{publicCardSetId}/card-item")
    public APIResponse<CardItemDetailResponse> createCardItem(
            @PathVariable(name = "publicCardSetId") UUID publicCardSetId,
            @Valid @RequestBody CreateCardItemRequest request) {
        APIResponse<CardItemDetailResponse> response = APIResponse.<CardItemDetailResponse>builder()
                .code(1000)
                .message("Thêm thẻ thành công")
                .data(flashcardService.createCardItem(publicCardSetId, request))
                .build();
        return response;
    }

    @PutMapping("/card-item")
    public APIResponse<CardItemDetailResponse> updateCardItem(@Valid @RequestBody CardItemRequest request) {
        APIResponse<CardItemDetailResponse> response = APIResponse.<CardItemDetailResponse>builder()
                .code(1000)
                .message("Cập nhật thẻ thành công")
                .data(flashcardService.updateCardItem(request))
                .build();
        return response;
    }

    @DeleteMapping("/card-item/{cardItemPublicId}")
    public APIResponse<Void> deleteCardItem(
            @PathVariable(name = "cardItemPublicId") UUID cardItemPublicId) {
        flashcardService.deleteCardItem(cardItemPublicId);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Xóa thẻ thành công")
                .build();
        return response;
    }

}
