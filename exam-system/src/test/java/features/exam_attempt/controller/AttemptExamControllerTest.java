package features.exam_attempt.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.exam.dto.response.ExamFieldResponse;
import com.example.exam_system.features.exam_attempt.dto.request.AnswerRequest;
import com.example.exam_system.features.exam_attempt.dto.request.AttemptStartRequest;
import com.example.exam_system.features.exam_attempt.dto.response.AttemptStartResponse;
import com.example.exam_system.features.exam_attempt.dto.response.AttemptSubmitResponse;
import com.example.exam_system.features.exam_attempt.service.ExamAttemptService;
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
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;
import java.util.UUID;

// Test các API làm bài thi: tất cả đều yêu cầu đăng nhập
@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc // Kích hoạt request giả lập đến controller
public class AttemptExamControllerTest {

    @Autowired
    private MockMvc mockMvc; // Tạo request giả lập -> API

    @Autowired
    private ObjectMapper objectMapper; // Chuyển object -> JSON

    @MockBean
    private ExamAttemptService examAttemptService; // Giả lập kết quả service trả về

    // ===================== Hàm tiện ích =====================

    // Danh sách đáp án học viên gửi lên
    private List<AnswerRequest> answers() {
        return List.of(
                AnswerRequest.builder().questionId(1L).optionId(11L).build(),
                AnswerRequest.builder().questionId(2L).optionId(null).build() // câu bỏ trống
        );
    }

    private ResultActions postJson(String url, Object body, Object... uriVars) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post(url, uriVars)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(body)));
    }

    // ===================== POST /exam-attempt =====================

    @Test
    @WithMockUser
    void startExam_validRequest_success() throws Exception {
        // Given
        UUID examId = UUID.randomUUID();
        UUID attemptId = UUID.randomUUID();
        AttemptStartRequest request = AttemptStartRequest.builder().publicExamId(examId).build();
        Mockito.when(examAttemptService.startExam(ArgumentMatchers.any(AttemptStartRequest.class)))
                .thenReturn(AttemptStartResponse.builder().publicAttemptId(attemptId).publicExamId(examId).build());

        // When - Then
        postJson("/exam-attempt", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã khởi tạo bài thi thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicAttemptId").value(attemptId.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicExamId").value(examId.toString()));

        // Kiểm tra publicExamId được truyền đúng xuống service
        ArgumentCaptor<AttemptStartRequest> captor = ArgumentCaptor.forClass(AttemptStartRequest.class);
        Mockito.verify(examAttemptService).startExam(captor.capture());
        Assertions.assertEquals(examId, captor.getValue().getPublicExamId());
    }

    @Test
    @WithMockUser
    void startExam_examNotFound_notFound() throws Exception {
        AttemptStartRequest request = AttemptStartRequest.builder().publicExamId(UUID.randomUUID()).build();
        Mockito.when(examAttemptService.startExam(ArgumentMatchers.any(AttemptStartRequest.class)))
                .thenThrow(new AppException(ErrorCode.EXAM_NOT_FOUND));

        postJson("/exam-attempt", request)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.EXAM_NOT_FOUND.getMessage()));
    }

    @Test
    void startExam_withoutLogin_unauthorized() throws Exception {
        // Chưa đăng nhập -> bị chặn ở tầng security, không gọi service
        postJson("/exam-attempt", AttemptStartRequest.builder().publicExamId(UUID.randomUUID()).build())
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(examAttemptService);
    }

    // ===================== GET /exam-attempt/question/{publicAttemptId} =====================

    @Test
    @WithMockUser
    void getQuestionForAttempt_validRequest_success() throws Exception {
        UUID attemptId = UUID.randomUUID();
        ExamFieldResponse response = new ExamFieldResponse(UUID.randomUUID(), "JLPT N3 - Đề số 1", "JLPT", 105, "N3");
        Mockito.when(examAttemptService.getQuestion(attemptId)).thenReturn(response);

        mockMvc.perform(MockMvcRequestBuilders.get("/exam-attempt/question/{publicAttemptId}", attemptId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("data.title").value("JLPT N3 - Đề số 1"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.duration").value(105));
    }

    @Test
    @WithMockUser
    void getQuestionForAttempt_attemptNotFound_notFound() throws Exception {
        UUID attemptId = UUID.randomUUID();
        Mockito.when(examAttemptService.getQuestion(attemptId))
                .thenThrow(new AppException(ErrorCode.EXAM_ATTEMPT_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.get("/exam-attempt/question/{publicAttemptId}", attemptId))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3003))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.EXAM_ATTEMPT_NOT_FOUND.getMessage()));
    }

    @Test
    @WithMockUser
    void getQuestionForAttempt_invalidUuid_badRequest() throws Exception {
        // publicAttemptId không phải UUID -> INVALID_REQUEST
        mockMvc.perform(MockMvcRequestBuilders.get("/exam-attempt/question/{publicAttemptId}", "123"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1006));
        Mockito.verifyNoInteractions(examAttemptService);
    }

    // ===================== POST /exam-attempt/auto-save/{publicAttemptId} =====================

    @Test
    @WithMockUser
    void autoSaveExam_validRequest_success() throws Exception {
        UUID attemptId = UUID.randomUUID();

        postJson("/exam-attempt/auto-save/{publicAttemptId}", answers(), attemptId)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Bài thi đã được lưu thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data").doesNotExist());

        // Kiểm tra danh sách đáp án được map đúng, kể cả câu bỏ trống (optionId = null)
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<AnswerRequest>> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(examAttemptService).autoSaveQuestion(ArgumentMatchers.eq(attemptId), captor.capture());
        Assertions.assertEquals(2, captor.getValue().size());
        Assertions.assertEquals(11L, captor.getValue().get(0).getOptionId());
        Assertions.assertNull(captor.getValue().get(1).getOptionId());
    }

    @Test
    @WithMockUser
    void autoSaveExam_attemptAlreadySubmitted_conflict() throws Exception {
        // Bài đã nộp thì không được lưu đè đáp án
        UUID attemptId = UUID.randomUUID();
        Mockito.doThrow(new AppException(ErrorCode.EXAM_ATTEMPT_SUBMIT))
                .when(examAttemptService).autoSaveQuestion(ArgumentMatchers.eq(attemptId), ArgumentMatchers.anyList());

        postJson("/exam-attempt/auto-save/{publicAttemptId}", answers(), attemptId)
                .andExpect(MockMvcResultMatchers.status().isConflict())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3004))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.EXAM_ATTEMPT_SUBMIT.getMessage()));
    }

    // ===================== POST /submit-exam/{publicAttemptId} =====================

    @Test
    @WithMockUser
    void submitExam_validRequest_success() throws Exception {
        UUID attemptId = UUID.randomUUID();
        AttemptSubmitResponse response = AttemptSubmitResponse.builder()
                .publicAttemptId(attemptId)
                .examName("JLPT N3 - Đề số 1")
                .totalScore(120.0)
                .correctAnswersCount("40/50")
                .isPassed(true)
                .message("Chúc mừng bạn đã đỗ")
                .build();
        Mockito.when(examAttemptService.submitExam(ArgumentMatchers.eq(attemptId), ArgumentMatchers.anyList()))
                .thenReturn(response);

        postJson("/submit-exam/{publicAttemptId}", answers(), attemptId)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicAttemptId").value(attemptId.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.totalScore").value(120.0))
                .andExpect(MockMvcResultMatchers.jsonPath("data.correctAnswersCount").value("40/50"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.isPassed").value(true));
    }

    @Test
    @WithMockUser
    void submitExam_attemptAlreadySubmitted_conflict() throws Exception {
        // Nộp bài lần 2 -> không cho thay đổi kết quả
        UUID attemptId = UUID.randomUUID();
        Mockito.when(examAttemptService.submitExam(ArgumentMatchers.eq(attemptId), ArgumentMatchers.anyList()))
                .thenThrow(new AppException(ErrorCode.EXAM_ATTEMPT_SUBMIT));

        postJson("/submit-exam/{publicAttemptId}", answers(), attemptId)
                .andExpect(MockMvcResultMatchers.status().isConflict())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3004));
    }

    @Test
    @WithMockUser
    void submitExam_malformedBody_badRequest() throws Exception {
        // Body phải là mảng đáp án, gửi object -> không đọc được JSON -> INVALID_REQUEST
        mockMvc.perform(MockMvcRequestBuilders.post("/submit-exam/{publicAttemptId}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content("{\"questionId\": 1}"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1006));
        Mockito.verifyNoInteractions(examAttemptService);
    }

    // ===================== DELETE /exam-attempt/{publicAttemptId} =====================

    @Test
    @WithMockUser
    void deleteAttempt_validRequest_success() throws Exception {
        UUID attemptId = UUID.randomUUID();

        mockMvc.perform(MockMvcRequestBuilders.delete("/exam-attempt/{publicAttemptId}", attemptId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã xóa thành công"));
        Mockito.verify(examAttemptService, Mockito.times(1)).deleteAttempt(attemptId);
    }

    @Test
    @WithMockUser
    void deleteAttempt_attemptSubmitted_conflict() throws Exception {
        // Chỉ xóa được bài thi vừa khởi tạo, bài đã nộp thì không được xóa
        UUID attemptId = UUID.randomUUID();
        Mockito.doThrow(new AppException(ErrorCode.EXAM_ATTEMPT_SUBMIT))
                .when(examAttemptService).deleteAttempt(attemptId);

        mockMvc.perform(MockMvcRequestBuilders.delete("/exam-attempt/{publicAttemptId}", attemptId))
                .andExpect(MockMvcResultMatchers.status().isConflict())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3004));
    }
}
