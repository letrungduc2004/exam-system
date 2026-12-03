package com.example.exam_system.features.flashcard.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.course.dto.request.CreateCourseRequest;
import com.example.exam_system.features.flashcard.dto.request.AddCardQuestionRequest;
import com.example.exam_system.features.flashcard.dto.request.AddWrongCardQuestionRequest;
import com.example.exam_system.features.flashcard.dto.request.AnswerCardQuestionRequest;
import com.example.exam_system.features.flashcard.dto.response.AnswerCardQuestionResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetQuestionsResponse;
import com.example.exam_system.features.flashcard.dto.request.CardItemRequest;
import com.example.exam_system.features.flashcard.dto.request.CreateQuestionCardSetRequest;
import com.example.exam_system.features.flashcard.dto.response.AddWrongCardQuestionResponse;
import com.example.exam_system.features.flashcard.dto.response.CardQuestionResponse;
import com.example.exam_system.features.flashcard.dto.response.MyCardSetResponse;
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

    // ===================== THẺ CÂU HỎI =====================

    // Bộ thẻ của chính người dùng (modal chọn bộ thẻ). kind: VOCAB | QUESTION, questionId: đánh dấu bộ đã chứa câu
    @GetMapping("/card-set/mine")
    public APIResponse<List<MyCardSetResponse>> getMyCardSet(
            @RequestParam(name = "kind", required = false) String kind,
            @RequestParam(name = "questionId", required = false) Long questionId) {
        APIResponse<List<MyCardSetResponse>> response = APIResponse.<List<MyCardSetResponse>>builder()
                .code(1000)
                .message("Danh sách bộ thẻ của bạn")
                .data(flashcardService.getMyCardSet(kind, questionId))
                .build();
        return response;
    }

    // Tạo bộ thẻ câu hỏi rỗng
    @PostMapping("/card-set/question")
    public APIResponse<MyCardSetResponse> createQuestionCardSet(@Valid @RequestBody CreateQuestionCardSetRequest request) {
        APIResponse<MyCardSetResponse> response = APIResponse.<MyCardSetResponse>builder()
                .code(1000)
                .message("Tạo bộ thẻ câu hỏi thành công")
                .data(flashcardService.createQuestionCardSet(request))
                .build();
        return response;
    }

    // Lưu 1 câu hỏi của lượt thi vào bộ thẻ câu hỏi
    @PostMapping("/card-set/{publicCardSetId}/questions")
    public APIResponse<CardQuestionResponse> addQuestionToCardSet(
            @PathVariable(name = "publicCardSetId") UUID publicCardSetId,
            @Valid @RequestBody AddCardQuestionRequest request) {
        APIResponse<CardQuestionResponse> response = APIResponse.<CardQuestionResponse>builder()
                .code(1000)
                .message("Đã lưu câu hỏi vào bộ thẻ")
                .data(flashcardService.addQuestionToCardSet(publicCardSetId, request))
                .build();
        return response;
    }

    // Lưu toàn bộ câu sai / bỏ trống của lượt thi vào bộ thẻ câu hỏi
    @PostMapping("/card-set/{publicCardSetId}/questions/wrong")
    public APIResponse<AddWrongCardQuestionResponse> addWrongQuestionsToCardSet(
            @PathVariable(name = "publicCardSetId") UUID publicCardSetId,
            @Valid @RequestBody AddWrongCardQuestionRequest request) {
        APIResponse<AddWrongCardQuestionResponse> response = APIResponse.<AddWrongCardQuestionResponse>builder()
                .code(1000)
                .message("Đã lưu các câu sai vào bộ thẻ")
                .data(flashcardService.addWrongQuestionsToCardSet(publicCardSetId, request))
                .build();
        return response;
    }

    // Gỡ 1 câu hỏi khỏi bộ thẻ câu hỏi
    @DeleteMapping("/card-set/{publicCardSetId}/questions/{questionId}")
    public APIResponse<Void> removeQuestionFromCardSet(
            @PathVariable(name = "publicCardSetId") UUID publicCardSetId,
            @PathVariable(name = "questionId") Long questionId) {
        flashcardService.removeQuestionFromCardSet(publicCardSetId, questionId);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Đã gỡ câu hỏi khỏi bộ thẻ")
                .build();
        return response;
    }

    // Câu hỏi để ôn (không kèm đáp án đúng). mode: all (mặc định) | unmastered
    @GetMapping("/card-set/{publicCardSetId}/questions")
    public APIResponse<CardSetQuestionsResponse> getCardSetQuestions(
            @PathVariable(name = "publicCardSetId") UUID publicCardSetId,
            @RequestParam(name = "mode", required = false) String mode) {
        APIResponse<CardSetQuestionsResponse> response = APIResponse.<CardSetQuestionsResponse>builder()
                .code(1000)
                .message("Danh sách câu hỏi ôn tập")
                .data(flashcardService.getCardSetQuestions(publicCardSetId, mode))
                .build();
        return response;
    }

    // Chấm 1 thẻ câu hỏi, cập nhật thống kê ôn tập
    @PostMapping("/card-question/{publicCardQuestionId}/answer")
    public APIResponse<AnswerCardQuestionResponse> answerCardQuestion(
            @PathVariable(name = "publicCardQuestionId") UUID publicCardQuestionId,
            @Valid @RequestBody AnswerCardQuestionRequest request) {
        APIResponse<AnswerCardQuestionResponse> response = APIResponse.<AnswerCardQuestionResponse>builder()
                .code(1000)
                .message("Đã chấm câu trả lời")
                .data(flashcardService.answerCardQuestion(publicCardQuestionId, request))
                .build();
        return response;
    }

}
