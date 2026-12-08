package features.exam.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.exam.dto.request.CreateExamPartRequest;
import com.example.exam_system.features.exam.dto.request.CreateExamRequest;
import com.example.exam_system.features.exam.dto.request.CreatePartRequest;
import com.example.exam_system.features.exam.dto.request.UpdateExamRequest;
import com.example.exam_system.features.exam.dto.response.AdminExamDetailResponse;
import com.example.exam_system.features.exam.dto.response.AdminExamResponse;
import com.example.exam_system.features.exam.dto.response.AdminPartResponse;
import com.example.exam_system.features.exam.service.ExamService;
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

// Test các API quản trị bài thi.
// Quyền ADMIN được kiểm tra ở tầng service (đã mock) nên ở đây chỉ test: chưa đăng nhập -> 401
@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc // Kích hoạt request giả lập đến controller
public class AdminExamControllerTest {

    @Autowired
    private MockMvc mockMvc; // Tạo request giả lập -> API

    @Autowired
    private ObjectMapper objectMapper; // Chuyển object -> JSON

    @MockBean
    private ExamService examService; // Giả lập kết quả service trả về

    // ===================== Hàm tiện ích =====================

    private CreateExamRequest validCreateRequest() {
        return CreateExamRequest.builder()
                .title("JLPT N3 - Đề số 1")
                .examType("JLPT")
                .level("N3")
                .difficulty(2)
                .price(100000.0)
                .discription("Đề thi thử JLPT N3")
                .parts(List.of(CreateExamPartRequest.builder()
                        .name("Từ vựng")
                        .duration(30)
                        .build()))
                .build();
    }

    private UpdateExamRequest validUpdateRequest() {
        return UpdateExamRequest.builder()
                .title("JLPT N3 - Đề số 1 (sửa)")
                .examType("JLPT")
                .level("N3")
                .difficulty(1)
                .price(0.0)
                .build();
    }

    private AdminExamDetailResponse detailResponse(UUID id) {
        return AdminExamDetailResponse.builder()
                .publicExamId(id)
                .title("JLPT N3 - Đề số 1")
                .examType("JLPT")
                .level("N3")
                .difficulty(2)
                .price(100000.0)
                .parts(List.of(new AdminPartResponse(1L, "Từ vựng", 30)))
                .build();
    }

    // Gửi POST kèm body JSON
    private ResultActions postJson(String url, Object body, Object... uriVars) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post(url, uriVars)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(body)));
    }

    // Gửi PUT kèm body JSON
    private ResultActions putJson(String url, Object body, Object... uriVars) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.put(url, uriVars)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(body)));
    }

    // ===================== GET /admin/exams =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void getExamForAdmin_defaultPageable_success() throws Exception {
        // Given
        AdminExamResponse exam = AdminExamResponse.builder()
                .publicExamId(UUID.randomUUID())
                .title("JLPT N3 - Đề số 1")
                .examType("JLPT")
                .totalPart(3L)
                .totalQuestion(50L)
                .build();
        Mockito.when(examService.getExamForAdmin(ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(exam), PageRequest.of(0, 10), 1));

        // When - Then
        mockMvc.perform(MockMvcRequestBuilders.get("/admin/exams"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách bài thi"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].title").value("JLPT N3 - Đề số 1"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].totalQuestion").value(50))
                .andExpect(MockMvcResultMatchers.jsonPath("data.page.totalElements").value(1));

        // Không truyền tham số -> dùng @PageableDefault: page 0, size 10, sắp xếp createdAt giảm dần
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        Mockito.verify(examService).getExamForAdmin(captor.capture());
        Pageable pageable = captor.getValue();
        Assertions.assertEquals(0, pageable.getPageNumber());
        Assertions.assertEquals(10, pageable.getPageSize());
        Assertions.assertEquals(Sort.Direction.DESC, pageable.getSort().getOrderFor("createdAt").getDirection());
    }

    @Test
    void getExamForAdmin_withoutLogin_unauthorized() throws Exception {
        // Endpoint quản trị không nằm trong danh sách public -> chặn ở tầng security
        mockMvc.perform(MockMvcRequestBuilders.get("/admin/exams"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(examService);
    }

    // ===================== GET /admin/exams/{examId} =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void getExamDetailForAdmin_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(examService.getExamDetailForAdmin(id)).thenReturn(detailResponse(id));

        mockMvc.perform(MockMvcRequestBuilders.get("/admin/exams/{examId}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Chi tiết bài thi"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicExamId").value(id.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.parts[0].partId").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("data.parts[0].name").value("Từ vựng"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getExamDetailForAdmin_examNotFound_notFound() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(examService.getExamDetailForAdmin(id))
                .thenThrow(new AppException(ErrorCode.EXAM_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.get("/admin/exams/{examId}", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.EXAM_NOT_FOUND.getMessage()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getExamDetailForAdmin_invalidUuid_badRequest() throws Exception {
        // examId không phải UUID -> MethodArgumentTypeMismatchException -> INVALID_REQUEST
        mockMvc.perform(MockMvcRequestBuilders.get("/admin/exams/{examId}", "abc"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1006));
        Mockito.verifyNoInteractions(examService);
    }

    // ===================== POST /admin/exams =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void createExamForAdmin_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(examService.createExamForAdmin(ArgumentMatchers.any(CreateExamRequest.class)))
                .thenReturn(detailResponse(id));

        postJson("/admin/exams", validCreateRequest())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Tạo bài thi thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicExamId").value(id.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.difficulty").value(2));

        // Kiểm tra body JSON được map đúng sang request truyền vào service
        ArgumentCaptor<CreateExamRequest> captor = ArgumentCaptor.forClass(CreateExamRequest.class);
        Mockito.verify(examService).createExamForAdmin(captor.capture());
        Assertions.assertEquals("JLPT N3 - Đề số 1", captor.getValue().getTitle());
        Assertions.assertEquals("Từ vựng", captor.getValue().getParts().get(0).getName());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createExamForAdmin_blankTitle_badRequest() throws Exception {
        CreateExamRequest request = validCreateRequest();
        request.setTitle(" ");

        postJson("/admin/exams", request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3002))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.EXAM_TITLE_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(examService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createExamForAdmin_difficultyOutOfRange_badRequest() throws Exception {
        // Độ khó chỉ được 1..3
        CreateExamRequest request = validCreateRequest();
        request.setDifficulty(4);

        postJson("/admin/exams", request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.EXAM_DIFFICULTY_INVALID.getMessage()));
        Mockito.verifyNoInteractions(examService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createExamForAdmin_emptyParts_badRequest() throws Exception {
        // Bài thi phải có ít nhất 1 phần thi
        CreateExamRequest request = validCreateRequest();
        request.setParts(List.of());

        postJson("/admin/exams", request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.EXAM_PARTS_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(examService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createExamForAdmin_invalidNestedPart_badRequest() throws Exception {
        // @Valid trên danh sách parts -> lỗi của phần thi con cũng bị chặn
        CreateExamRequest request = validCreateRequest();
        request.setParts(List.of(CreateExamPartRequest.builder().name("Từ vựng").duration(0).build()));

        postJson("/admin/exams", request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.PART_DURATION_POSITIVE.getMessage()));
        Mockito.verifyNoInteractions(examService);
    }

    // ===================== PUT /admin/exams/{examId} =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateExamForAdmin_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(examService.updateExamForAdmin(ArgumentMatchers.eq(id), ArgumentMatchers.any(UpdateExamRequest.class)))
                .thenReturn(detailResponse(id));

        putJson("/admin/exams/{examId}", validUpdateRequest(), id)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Cập nhật bài thi thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicExamId").value(id.toString()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateExamForAdmin_examNotFound_notFound() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(examService.updateExamForAdmin(ArgumentMatchers.eq(id), ArgumentMatchers.any(UpdateExamRequest.class)))
                .thenThrow(new AppException(ErrorCode.EXAM_NOT_FOUND));

        putJson("/admin/exams/{examId}", validUpdateRequest(), id)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3000));
    }

    // ===================== POST /admin/exams/{examId}/parts =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void createPartForAdmin_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        CreatePartRequest request = CreatePartRequest.builder().name("Đọc hiểu").duration(60).build();
        Mockito.when(examService.createPartForAdmin(ArgumentMatchers.eq(id), ArgumentMatchers.any(CreatePartRequest.class)))
                .thenReturn(detailResponse(id));

        postJson("/admin/exams/{examId}/parts", request, id)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Thêm phần thi thành công"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createPartForAdmin_nonPositiveDuration_badRequest() throws Exception {
        CreatePartRequest request = CreatePartRequest.builder().name("Đọc hiểu").duration(-5).build();

        postJson("/admin/exams/{examId}/parts", request, UUID.randomUUID())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.PART_DURATION_POSITIVE.getMessage()));
        Mockito.verifyNoInteractions(examService);
    }

    // ===================== DELETE /admin/exams/{examId}/parts/{partId} =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void deletePartForAdmin_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(examService.deletePartForAdmin(id, 2L)).thenReturn(detailResponse(id));

        mockMvc.perform(MockMvcRequestBuilders.delete("/admin/exams/{examId}/parts/{partId}", id, 2L))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Xóa phần thi thành công"));
        Mockito.verify(examService, Mockito.times(1)).deletePartForAdmin(id, 2L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deletePartForAdmin_lastPart_conflict() throws Exception {
        // Không được xóa phần thi cuối cùng của bài thi
        UUID id = UUID.randomUUID();
        Mockito.when(examService.deletePartForAdmin(id, 1L))
                .thenThrow(new AppException(ErrorCode.PART_LAST_DELETE));

        mockMvc.perform(MockMvcRequestBuilders.delete("/admin/exams/{examId}/parts/{partId}", id, 1L))
                .andExpect(MockMvcResultMatchers.status().isConflict())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3010))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.PART_LAST_DELETE.getMessage()));
    }

    // ===================== DELETE /admin/exams/{examId}/questions/{questionId} =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteQuestionForAdmin_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(examService.deleteQuestionForAdmin(id, 10L)).thenReturn(detailResponse(id));

        mockMvc.perform(MockMvcRequestBuilders.delete("/admin/exams/{examId}/questions/{questionId}", id, 10L))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Xóa câu hỏi thành công"));
        Mockito.verify(examService, Mockito.times(1)).deleteQuestionForAdmin(id, 10L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteQuestionForAdmin_questionInUse_conflict() throws Exception {
        // Câu hỏi đã có bình luận/báo cáo -> không cho xóa
        UUID id = UUID.randomUUID();
        Mockito.when(examService.deleteQuestionForAdmin(id, 10L))
                .thenThrow(new AppException(ErrorCode.QUESTION_IN_USE));

        mockMvc.perform(MockMvcRequestBuilders.delete("/admin/exams/{examId}/questions/{questionId}", id, 10L))
                .andExpect(MockMvcResultMatchers.status().isConflict())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3009))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.QUESTION_IN_USE.getMessage()));
    }
}
