package features.flashcard.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.flashcard.dto.request.AddCardQuestionRequest;
import com.example.exam_system.features.flashcard.dto.request.AddWrongCardQuestionRequest;
import com.example.exam_system.features.flashcard.dto.request.AnswerCardQuestionRequest;
import com.example.exam_system.features.flashcard.dto.request.CreateCardItemRequest;
import com.example.exam_system.features.flashcard.dto.request.CreateCardSetRequest;
import com.example.exam_system.features.flashcard.dto.request.UpdateCardSetRequest;
import com.example.exam_system.features.flashcard.dto.response.AddWrongCardQuestionResponse;
import com.example.exam_system.features.flashcard.dto.response.AnswerCardQuestionResponse;
import com.example.exam_system.features.flashcard.dto.response.CardItemDetailResponse;
import com.example.exam_system.features.flashcard.dto.response.CardQuestionResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetDetailResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetInfoResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetResponse;
import com.example.exam_system.features.flashcard.dto.response.MyCardSetResponse;
import com.example.exam_system.features.flashcard.service.FlashCardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;
import java.util.UUID;

// Test các API bộ thẻ (flashcard):
// - GET /card: public (không cần đăng nhập)
// - Các API còn lại: bắt buộc đăng nhập
@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc // Kích hoạt request giả lập đến controller
public class FlashCardControllerTest {

    @Autowired
    private MockMvc mockMvc; // Tạo request giả lập -> API

    @Autowired
    private ObjectMapper objectMapper; // Chuyển object -> JSON

    @MockBean
    private FlashCardService flashCardService; // Giả lập kết quả service trả về

    private ResultActions sendJson(MockHttpServletRequestBuilder builder, Object body) throws Exception {
        return mockMvc.perform(builder
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(body)));
    }

    private CreateCardItemRequest cardItemRequest() {
        return CreateCardItemRequest.builder()
                .word("水")
                .hiragana("みず")
                .meaning("Nước")
                .type("Danh từ")
                .build();
    }

    // ===================== GET /card =====================

    @Test
    void getCardSet_withoutLoginAndType_success() throws Exception {
        // Endpoint public: không đăng nhập, không truyền type -> service nhận null
        CardSetResponse cardSet = CardSetResponse.builder()
                .publicCardSetId(UUID.randomUUID())
                .name("Từ vựng N5 - Bài 1")
                .level("N5")
                .type("he_thong")
                .build();
        Mockito.when(flashCardService.getCardSet(ArgumentMatchers.isNull())).thenReturn(List.of(cardSet));

        mockMvc.perform(MockMvcRequestBuilders.get("/card"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách bộ thẻ"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.length()").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("data[0].name").value("Từ vựng N5 - Bài 1"));
        Mockito.verify(flashCardService).getCardSet(ArgumentMatchers.isNull());
    }

    @Test
    @WithMockUser
    void getCardSet_withType_passTypeToService() throws Exception {
        Mockito.when(flashCardService.getCardSet("ca_nhan")).thenReturn(List.of());

        mockMvc.perform(MockMvcRequestBuilders.get("/card").param("type", "ca_nhan"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("data").isEmpty());
        Mockito.verify(flashCardService).getCardSet("ca_nhan");
    }

    // ===================== GET /card-set =====================

    @Test
    @WithMockUser
    void getCardSetInfo_defaultPageable_success() throws Exception {
        CardSetInfoResponse info = new CardSetInfoResponse(UUID.randomUUID(), "Từ vựng N5 - Bài 1",
                "N5", "he_thong", "Bộ thẻ cơ bản", 20L);
        Mockito.when(flashCardService.getCardSetInfo(ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(info), PageRequest.of(0, 15), 1));

        mockMvc.perform(MockMvcRequestBuilders.get("/card-set"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].name").value("Từ vựng N5 - Bài 1"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].cardSetItem").value(20))
                .andExpect(MockMvcResultMatchers.jsonPath("data.page.totalElements").value(1));

        // @PageableDefault: page 0, size 15, bộ thẻ mới nhất (id giảm dần) lên đầu
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        Mockito.verify(flashCardService).getCardSetInfo(captor.capture());
        Pageable pageable = captor.getValue();
        Assertions.assertEquals(0, pageable.getPageNumber());
        Assertions.assertEquals(15, pageable.getPageSize());
        Assertions.assertEquals(Sort.Direction.DESC, pageable.getSort().getOrderFor("id").getDirection());
    }

    @Test
    void getCardSetInfo_withoutLogin_unauthorized() throws Exception {
        // /card-set không nằm trong PUBLIC_GET_ENDPOINT -> chưa đăng nhập bị chặn
        mockMvc.perform(MockMvcRequestBuilders.get("/card-set"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(flashCardService);
    }

    // ===================== POST /card-set =====================

    @Test
    @WithMockUser
    void createCard_validRequest_success() throws Exception {
        CreateCardSetRequest request = CreateCardSetRequest.builder()
                .name("Từ vựng N5 - Bài 1")
                .level("N5")
                .cardItem(List.of(cardItemRequest()))
                .build();

        sendJson(MockMvcRequestBuilders.post("/card-set"), request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Tạo danh sách bộ thẻ thành công"));

        // Kiểm tra dữ liệu bộ thẻ và danh sách thẻ được truyền đúng xuống service
        ArgumentCaptor<CreateCardSetRequest> captor = ArgumentCaptor.forClass(CreateCardSetRequest.class);
        Mockito.verify(flashCardService).createCard(captor.capture());
        Assertions.assertEquals("Từ vựng N5 - Bài 1", captor.getValue().getName());
        Assertions.assertEquals(1, captor.getValue().getCardItem().size());
        Assertions.assertEquals("水", captor.getValue().getCardItem().get(0).getWord());
    }

    @Test
    @WithMockUser
    void createCard_invalidLevel_badRequest() throws Exception {
        // level chỉ chấp nhận N1 - N5
        CreateCardSetRequest request = CreateCardSetRequest.builder()
                .name("Từ vựng N5 - Bài 1")
                .level("N6")
                .cardItem(List.of(cardItemRequest()))
                .build();

        sendJson(MockMvcRequestBuilders.post("/card-set"), request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.CARD_SET_LEVEL_INVALID.getMessage()));
        Mockito.verifyNoInteractions(flashCardService);
    }

    @Test
    @WithMockUser
    void createCard_emptyCardItemList_badRequest() throws Exception {
        // Bộ thẻ phải có ít nhất 1 thẻ
        CreateCardSetRequest request = CreateCardSetRequest.builder()
                .name("Từ vựng N5 - Bài 1")
                .level("N5")
                .cardItem(List.of())
                .build();

        sendJson(MockMvcRequestBuilders.post("/card-set"), request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.CARD_ITEM_LIST_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(flashCardService);
    }

    // ===================== GET /card-set/{publicCardSetId} =====================

    @Test
    @WithMockUser
    void getCardSetDetail_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        CardSetDetailResponse response = CardSetDetailResponse.builder()
                .publicCardSetId(id)
                .name("Từ vựng N5 - Bài 1")
                .level("N5")
                .itemList(List.of(new CardItemDetailResponse(UUID.randomUUID(), "水", "みず", "Nước", "Danh từ")))
                .build();
        Mockito.when(flashCardService.getCardSetDetail(id)).thenReturn(response);

        mockMvc.perform(MockMvcRequestBuilders.get("/card-set/{publicCardSetId}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Chi tiết bộ thẻ"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicCardSetId").value(id.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.itemList[0].word").value("水"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.itemList[0].meaning").value("Nước"));
    }

    @Test
    @WithMockUser
    void getCardSetDetail_cardSetNotFound_badRequest() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(flashCardService.getCardSetDetail(id))
                .thenThrow(new AppException(ErrorCode.FLASHCARD_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.get("/card-set/{publicCardSetId}", id))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.FLASHCARD_NOT_FOUND.getMessage()));
    }

    @Test
    @WithMockUser
    void getCardSetDetail_invalidUuid_badRequest() throws Exception {
        // Path variable không phải UUID -> không ép kiểu được -> INVALID_REQUEST
        mockMvc.perform(MockMvcRequestBuilders.get("/card-set/{publicCardSetId}", "abc"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1006));
        Mockito.verifyNoInteractions(flashCardService);
    }

    // ===================== PUT /card-set =====================

    @Test
    @WithMockUser
    void updateCardSet_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        UpdateCardSetRequest request = UpdateCardSetRequest.builder()
                .publicCardSetId(id)
                .name("Từ vựng N5 - Bài 1 (sửa)")
                .level("N5")
                .build();
        Mockito.when(flashCardService.updateCardSet(ArgumentMatchers.any(UpdateCardSetRequest.class)))
                .thenReturn(CardSetDetailResponse.builder().publicCardSetId(id).name("Từ vựng N5 - Bài 1 (sửa)").build());

        sendJson(MockMvcRequestBuilders.put("/card-set"), request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Cập nhật bộ thẻ thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.name").value("Từ vựng N5 - Bài 1 (sửa)"));
    }

    @Test
    @WithMockUser
    void updateCardSet_notOwner_badRequest() throws Exception {
        // Sửa bộ thẻ của người khác -> service chặn
        UpdateCardSetRequest request = UpdateCardSetRequest.builder()
                .publicCardSetId(UUID.randomUUID())
                .name("Bộ thẻ của người khác")
                .level("N5")
                .build();
        Mockito.when(flashCardService.updateCardSet(ArgumentMatchers.any(UpdateCardSetRequest.class)))
                .thenThrow(new AppException(ErrorCode.FLASHCARD_INVALID));

        sendJson(MockMvcRequestBuilders.put("/card-set"), request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.FLASHCARD_INVALID.getMessage()));
    }

    // ===================== DELETE /card-set/{publicCardSetId} =====================

    @Test
    @WithMockUser
    void deleteCardSet_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(MockMvcRequestBuilders.delete("/card-set/{publicCardSetId}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Xóa bộ thẻ thành công"));
        Mockito.verify(flashCardService).deleteCardSet(id);
    }

    // ===================== POST /card-set/{publicCardSetId}/card-item =====================

    @Test
    @WithMockUser
    void createCardItem_validRequest_success() throws Exception {
        UUID setId = UUID.randomUUID();
        Mockito.when(flashCardService.createCardItem(ArgumentMatchers.eq(setId), ArgumentMatchers.any(CreateCardItemRequest.class)))
                .thenReturn(new CardItemDetailResponse(UUID.randomUUID(), "水", "みず", "Nước", "Danh từ"));

        sendJson(MockMvcRequestBuilders.post("/card-set/{publicCardSetId}/card-item", setId), cardItemRequest())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Thêm thẻ thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.word").value("水"));
    }

    @Test
    @WithMockUser
    void createCardItem_blankWord_badRequest() throws Exception {
        CreateCardItemRequest request = cardItemRequest();
        request.setWord("  ");

        sendJson(MockMvcRequestBuilders.post("/card-set/{publicCardSetId}/card-item", UUID.randomUUID()), request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.CARD_ITEM_WORD_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(flashCardService);
    }

    // ===================== DELETE /card-item/{cardItemPublicId} =====================

    @Test
    @WithMockUser
    void deleteCardItem_cardItemNotFound_badRequest() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.doThrow(new AppException(ErrorCode.CARD_ITEM_NOT_FOUND)).when(flashCardService).deleteCardItem(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/card-item/{cardItemPublicId}", id))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.CARD_ITEM_NOT_FOUND.getMessage()));
    }

    // ===================== GET /card-set/mine =====================

    @Test
    @WithMockUser
    void getMyCardSet_withParams_passParamsToService() throws Exception {
        // "/card-set/mine" phải khớp endpoint riêng, không bị hiểu nhầm thành /card-set/{publicCardSetId}
        MyCardSetResponse mine = MyCardSetResponse.builder()
                .publicCardSetId(UUID.randomUUID())
                .name("Câu sai N3")
                .kind("QUESTION")
                .totalCard(5L)
                .containsQuestion(true)
                .build();
        Mockito.when(flashCardService.getMyCardSet("QUESTION", 5L)).thenReturn(List.of(mine));

        mockMvc.perform(MockMvcRequestBuilders.get("/card-set/mine")
                        .param("kind", "QUESTION")
                        .param("questionId", "5"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách bộ thẻ của bạn"))
                .andExpect(MockMvcResultMatchers.jsonPath("data[0].containsQuestion").value(true));
        Mockito.verify(flashCardService).getMyCardSet("QUESTION", 5L);
        Mockito.verify(flashCardService, Mockito.never()).getCardSetDetail(ArgumentMatchers.any());
    }

    // ===================== POST /card-set/{publicCardSetId}/questions =====================

    @Test
    @WithMockUser
    void addQuestionToCardSet_validRequest_success() throws Exception {
        UUID setId = UUID.randomUUID();
        UUID attemptId = UUID.randomUUID();
        AddCardQuestionRequest request = AddCardQuestionRequest.builder()
                .questionId(5L)
                .publicAttemptId(attemptId)
                .build();
        Mockito.when(flashCardService.addQuestionToCardSet(ArgumentMatchers.eq(setId), ArgumentMatchers.any(AddCardQuestionRequest.class)))
                .thenReturn(CardQuestionResponse.builder().publicCardSetId(setId).questionId(5L).build());

        sendJson(MockMvcRequestBuilders.post("/card-set/{publicCardSetId}/questions", setId), request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã lưu câu hỏi vào bộ thẻ"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.questionId").value(5));

        ArgumentCaptor<AddCardQuestionRequest> captor = ArgumentCaptor.forClass(AddCardQuestionRequest.class);
        Mockito.verify(flashCardService).addQuestionToCardSet(ArgumentMatchers.eq(setId), captor.capture());
        Assertions.assertEquals(attemptId, captor.getValue().getPublicAttemptId());
    }

    @Test
    @WithMockUser
    void addQuestionToCardSet_duplicated_conflict() throws Exception {
        // Câu hỏi đã có trong bộ thẻ -> 409
        AddCardQuestionRequest request = AddCardQuestionRequest.builder()
                .questionId(5L)
                .publicAttemptId(UUID.randomUUID())
                .build();
        Mockito.when(flashCardService.addQuestionToCardSet(ArgumentMatchers.any(UUID.class), ArgumentMatchers.any(AddCardQuestionRequest.class)))
                .thenThrow(new AppException(ErrorCode.CARD_QUESTION_DUPLICATED));

        sendJson(MockMvcRequestBuilders.post("/card-set/{publicCardSetId}/questions", UUID.randomUUID()), request)
                .andExpect(MockMvcResultMatchers.status().isConflict())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.CARD_QUESTION_DUPLICATED.getMessage()));
    }

    @Test
    @WithMockUser
    void addQuestionToCardSet_missingQuestionId_badRequest() throws Exception {
        AddCardQuestionRequest request = AddCardQuestionRequest.builder()
                .publicAttemptId(UUID.randomUUID())
                .build();

        sendJson(MockMvcRequestBuilders.post("/card-set/{publicCardSetId}/questions", UUID.randomUUID()), request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3002))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.QUESTION_ID_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(flashCardService);
    }

    // ===================== POST /card-set/{publicCardSetId}/questions/wrong =====================

    @Test
    @WithMockUser
    void addWrongQuestionsToCardSet_validRequest_success() throws Exception {
        UUID setId = UUID.randomUUID();
        AddWrongCardQuestionRequest request = AddWrongCardQuestionRequest.builder()
                .publicAttemptId(UUID.randomUUID())
                .build();
        Mockito.when(flashCardService.addWrongQuestionsToCardSet(ArgumentMatchers.eq(setId), ArgumentMatchers.any(AddWrongCardQuestionRequest.class)))
                .thenReturn(AddWrongCardQuestionResponse.builder().publicCardSetId(setId).added(3).skipped(2).build());

        sendJson(MockMvcRequestBuilders.post("/card-set/{publicCardSetId}/questions/wrong", setId), request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã lưu các câu sai vào bộ thẻ"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.added").value(3))
                .andExpect(MockMvcResultMatchers.jsonPath("data.skipped").value(2));
    }

    @Test
    @WithMockUser
    void addWrongQuestionsToCardSet_attemptNotSubmitted_badRequest() throws Exception {
        // Bài thi chưa nộp -> chưa có kết quả đúng/sai để lưu
        AddWrongCardQuestionRequest request = AddWrongCardQuestionRequest.builder()
                .publicAttemptId(UUID.randomUUID())
                .build();
        Mockito.when(flashCardService.addWrongQuestionsToCardSet(ArgumentMatchers.any(UUID.class), ArgumentMatchers.any(AddWrongCardQuestionRequest.class)))
                .thenThrow(new AppException(ErrorCode.EXAM_ATTEMPT_NOT_SUBMITTED));

        sendJson(MockMvcRequestBuilders.post("/card-set/{publicCardSetId}/questions/wrong", UUID.randomUUID()), request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.EXAM_ATTEMPT_NOT_SUBMITTED.getMessage()));
    }

    // ===================== DELETE /card-set/{publicCardSetId}/questions/{questionId} =====================

    @Test
    @WithMockUser
    void removeQuestionFromCardSet_validRequest_success() throws Exception {
        UUID setId = UUID.randomUUID();

        mockMvc.perform(MockMvcRequestBuilders.delete("/card-set/{publicCardSetId}/questions/{questionId}", setId, 5L))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã gỡ câu hỏi khỏi bộ thẻ"));
        Mockito.verify(flashCardService).removeQuestionFromCardSet(setId, 5L);
    }

    // ===================== GET /card-set/{publicCardSetId}/questions =====================

    @Test
    @WithMockUser
    void getCardSetQuestions_invalidMode_badRequest() throws Exception {
        // mode chỉ được là all hoặc unmastered
        UUID setId = UUID.randomUUID();
        Mockito.when(flashCardService.getCardSetQuestions(setId, "random"))
                .thenThrow(new AppException(ErrorCode.CARD_QUESTION_MODE_INVALID));

        mockMvc.perform(MockMvcRequestBuilders.get("/card-set/{publicCardSetId}/questions", setId).param("mode", "random"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.CARD_QUESTION_MODE_INVALID.getMessage()));
    }

    // ===================== POST /card-question/{publicCardQuestionId}/answer =====================

    @Test
    @WithMockUser
    void answerCardQuestion_validRequest_success() throws Exception {
        UUID cardQuestionId = UUID.randomUUID();
        Mockito.when(flashCardService.answerCardQuestion(ArgumentMatchers.eq(cardQuestionId), ArgumentMatchers.any(AnswerCardQuestionRequest.class)))
                .thenReturn(AnswerCardQuestionResponse.builder()
                        .publicCardQuestionId(cardQuestionId)
                        .correct(true)
                        .selectedOptionId(10L)
                        .correctOptionId(10L)
                        .correctCount(3)
                        .mastered(true)
                        .build());

        sendJson(MockMvcRequestBuilders.post("/card-question/{publicCardQuestionId}/answer", cardQuestionId),
                AnswerCardQuestionRequest.builder().optionId(10L).build())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã chấm câu trả lời"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.correct").value(true))
                .andExpect(MockMvcResultMatchers.jsonPath("data.mastered").value(true));
    }

    @Test
    @WithMockUser
    void answerCardQuestion_missingOptionId_badRequest() throws Exception {
        sendJson(MockMvcRequestBuilders.post("/card-question/{publicCardQuestionId}/answer", UUID.randomUUID()),
                new AnswerCardQuestionRequest())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.OPTION_ID_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(flashCardService);
    }

    @Test
    void answerCardQuestion_withoutLogin_unauthorized() throws Exception {
        sendJson(MockMvcRequestBuilders.post("/card-question/{publicCardQuestionId}/answer", UUID.randomUUID()),
                AnswerCardQuestionRequest.builder().optionId(10L).build())
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(flashCardService);
    }
}
