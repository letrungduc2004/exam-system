package features.exam_attempt.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.exam.dto.request.QuestionCommentRequest;
import com.example.exam_system.features.exam.dto.response.QuestionCommentResponse;
import com.example.exam_system.features.exam_attempt.dto.request.AIChatRequest;
import com.example.exam_system.features.exam_attempt.dto.response.AttemptDetailResponse;
import com.example.exam_system.features.exam_attempt.dto.response.AttemptHistoryResponse;
import com.example.exam_system.features.exam_attempt.service.AttemptHistoryService;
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;
import java.util.UUID;

// Test các API lịch sử làm bài, chat AI, bình luận và báo cáo câu hỏi: tất cả đều yêu cầu đăng nhập
@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc // Kích hoạt request giả lập đến controller
public class AttemptHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc; // Tạo request giả lập -> API

    @Autowired
    private ObjectMapper objectMapper; // Chuyển object -> JSON

    @MockBean
    private AttemptHistoryService attemptHistoryService; // Giả lập kết quả service trả về

    private ResultActions postJson(String url, Object body) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(body)));
    }

    // ===================== GET /attempt-history =====================

    @Test
    @WithMockUser
    void getAttemptHistory_defaultPageable_success() throws Exception {
        // Given
        AttemptHistoryResponse history = AttemptHistoryResponse.builder()
                .publicAttemptId(UUID.randomUUID())
                .examTitle("JLPT N3 - Đề số 1")
                .totalScore("120")
                .correctAnswersCount("40/50")
                .isPassed(true)
                .build();
        Mockito.when(attemptHistoryService.getAttemptHistory(ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(history), PageRequest.of(0, 10), 1));

        // When - Then
        mockMvc.perform(MockMvcRequestBuilders.get("/attempt-history"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].examTitle").value("JLPT N3 - Đề số 1"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].isPassed").value(true))
                .andExpect(MockMvcResultMatchers.jsonPath("data.page.totalElements").value(1));

        // @PageableDefault: page 0, size 10, bài làm mới nhất (startTime giảm dần) lên đầu
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        Mockito.verify(attemptHistoryService).getAttemptHistory(captor.capture());
        Pageable pageable = captor.getValue();
        Assertions.assertEquals(0, pageable.getPageNumber());
        Assertions.assertEquals(10, pageable.getPageSize());
        Assertions.assertEquals(Sort.Direction.DESC, pageable.getSort().getOrderFor("startTime").getDirection());
    }

    @Test
    void getAttemptHistory_withoutLogin_unauthorized() throws Exception {
        // Lịch sử là dữ liệu cá nhân -> chưa đăng nhập bị chặn, không gọi service
        mockMvc.perform(MockMvcRequestBuilders.get("/attempt-history"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(attemptHistoryService);
    }

    // ===================== GET /attempt-history/details/{publicAttemptId} =====================

    @Test
    @WithMockUser
    void getAttemptDetailHistory_validRequest_success() throws Exception {
        UUID attemptId = UUID.randomUUID();
        AttemptDetailResponse response = AttemptDetailResponse.builder()
                .publicAttemptId(attemptId)
                .totalScore("120")
                .correctAnswersCount("40/50")
                .isPassed(false)
                .message("Chưa đạt điểm liệt phần Đọc hiểu")
                .build();
        Mockito.when(attemptHistoryService.getDetailAttemptHistory(attemptId)).thenReturn(response);

        mockMvc.perform(MockMvcRequestBuilders.get("/attempt-history/details/{publicAttemptId}", attemptId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicAttemptId").value(attemptId.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.totalScore").value("120"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.isPassed").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("data.message").value("Chưa đạt điểm liệt phần Đọc hiểu"));
    }

    @Test
    @WithMockUser
    void getAttemptDetailHistory_attemptNotFound_notFound() throws Exception {
        UUID attemptId = UUID.randomUUID();
        Mockito.when(attemptHistoryService.getDetailAttemptHistory(attemptId))
                .thenThrow(new AppException(ErrorCode.EXAM_ATTEMPT_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.get("/attempt-history/details/{publicAttemptId}", attemptId))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3003))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.EXAM_ATTEMPT_NOT_FOUND.getMessage()));
    }

    // ===================== POST /ai-chat =====================

    @Test
    @WithMockUser
    void aiChat_validRequest_success() throws Exception {
        AIChatRequest request = AIChatRequest.builder()
                .questionId(5L)
                .request("Vì sao đáp án B đúng?")
                .build();
        Mockito.when(attemptHistoryService.AIChatClient(ArgumentMatchers.any(AIChatRequest.class)))
                .thenReturn("Vì ngữ pháp ～ばかりに diễn tả nguyên nhân dẫn đến kết quả xấu.");

        postJson("/ai-chat", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("data")
                        .value("Vì ngữ pháp ～ばかりに diễn tả nguyên nhân dẫn đến kết quả xấu."));

        // Kiểm tra câu hỏi và nội dung chat được truyền đúng xuống service
        ArgumentCaptor<AIChatRequest> captor = ArgumentCaptor.forClass(AIChatRequest.class);
        Mockito.verify(attemptHistoryService).AIChatClient(captor.capture());
        Assertions.assertEquals(5L, captor.getValue().getQuestionId());
        Assertions.assertEquals("Vì sao đáp án B đúng?", captor.getValue().getRequest());
    }

    // ===================== GET /exam-history/comment/{questionId} =====================

    @Test
    @WithMockUser
    void getComment_validRequest_success() throws Exception {
        Mockito.when(attemptHistoryService.getAllComment(5L)).thenReturn(List.of(
                QuestionCommentResponse.builder().fullName("Lê Trung Đức").content("Câu này khó quá").build()));

        mockMvc.perform(MockMvcRequestBuilders.get("/exam-history/comment/{questionId}", 5L))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("data.length()").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("data[0].fullName").value("Lê Trung Đức"))
                .andExpect(MockMvcResultMatchers.jsonPath("data[0].content").value("Câu này khó quá"));
    }

    // ===================== POST /exam-history/comment =====================

    @Test
    @WithMockUser
    void createQuestionComment_validRequest_success() throws Exception {
        QuestionCommentRequest request = QuestionCommentRequest.builder()
                .questionId(5L)
                .content("Câu này khó quá")
                .build();

        postJson("/exam-history/comment", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã lưu câu hỏi thành công "));

        ArgumentCaptor<QuestionCommentRequest> captor = ArgumentCaptor.forClass(QuestionCommentRequest.class);
        Mockito.verify(attemptHistoryService).saveQuestionComment(captor.capture());
        Assertions.assertEquals(5L, captor.getValue().getQuestionId());
        Assertions.assertEquals("Câu này khó quá", captor.getValue().getContent());
    }

    // ===================== POST /exam-history/report =====================

    @Test
    @WithMockUser
    void createReportQuestion_validRequest_success() throws Exception {
        QuestionCommentRequest request = QuestionCommentRequest.builder()
                .questionId(5L)
                .content("Đáp án sai")
                .build();

        postJson("/exam-history/report", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã lưu báo cáo thành công"));
        Mockito.verify(attemptHistoryService, Mockito.times(1))
                .createReportQuestion(ArgumentMatchers.any(QuestionCommentRequest.class));
    }

    @Test
    @WithMockUser
    void createReportQuestion_duplicated_badRequest() throws Exception {
        // Đã báo cáo câu hỏi này rồi -> không cho báo cáo lại
        QuestionCommentRequest request = QuestionCommentRequest.builder()
                .questionId(5L)
                .content("Đáp án sai")
                .build();
        Mockito.doThrow(new AppException(ErrorCode.QUESTION_REPORT_DUPLICATED))
                .when(attemptHistoryService).createReportQuestion(ArgumentMatchers.any(QuestionCommentRequest.class));

        postJson("/exam-history/report", request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.QUESTION_REPORT_DUPLICATED.getMessage()));
    }
}
