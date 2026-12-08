package features.exam.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.exam.dto.response.ExamDetailResponse;
import com.example.exam_system.features.exam.dto.response.ExamResponse;
import com.example.exam_system.features.exam.service.ExamService;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;
import java.util.UUID;

// Test các API bài thi phía người dùng:
// - GET /exams: public (không cần đăng nhập)
// - GET /exams/detail/{examId}: cần đăng nhập
@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc // Kích hoạt request giả lập đến controller
public class ExamControllerTest {

    @Autowired
    private MockMvc mockMvc; // Tạo request giả lập -> API

    @MockBean
    private ExamService examService; // Giả lập kết quả service trả về

    private ExamResponse examResponse() {
        return ExamResponse.builder()
                .publicExamId(UUID.randomUUID())
                .title("JLPT N3 - Đề số 1")
                .examType("JLPT")
                .level("N3")
                .duration(105)
                .isPurchased(false)
                .build();
    }

    // ===================== GET /exams =====================

    @Test
    void getExam_withoutParamsAndLogin_defaultPageable() throws Exception {
        // Given: endpoint public, không truyền bộ lọc
        Mockito.when(examService.getExam(ArgumentMatchers.isNull(), ArgumentMatchers.isNull(), ArgumentMatchers.isNull(),
                        ArgumentMatchers.isNull(), ArgumentMatchers.isNull(), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(examResponse()), PageRequest.of(0, 9), 1));

        // When - Then
        mockMvc.perform(MockMvcRequestBuilders.get("/exams"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách bài kiểm tra"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].title").value("JLPT N3 - Đề số 1"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].isPurchased").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("data.page.totalElements").value(1));

        // @PageableDefault: page 0, size 9, sắp xếp theo price tăng dần
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        Mockito.verify(examService).getExam(ArgumentMatchers.isNull(), ArgumentMatchers.isNull(), ArgumentMatchers.isNull(),
                ArgumentMatchers.isNull(), ArgumentMatchers.isNull(), captor.capture());
        Pageable pageable = captor.getValue();
        Assertions.assertEquals(0, pageable.getPageNumber());
        Assertions.assertEquals(9, pageable.getPageSize());
        Assertions.assertEquals(Sort.Direction.ASC, pageable.getSort().getOrderFor("price").getDirection());
    }

    @Test
    void getExam_withFilters_passParamsToService() throws Exception {
        // Given: tham số dạng danh sách (lặp key hoặc phân tách dấu phẩy) và khoảng giá
        Mockito.when(examService.getExam(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(),
                        ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(1, 5), 0));

        mockMvc.perform(MockMvcRequestBuilders.get("/exams")
                        .param("examType", "JLPT", "BJT")
                        .param("difficulty", "1,2")
                        .param("level", "N3")
                        .param("priceFrom", "50000")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("data.content").isEmpty());

        // Then: controller chuyển đúng bộ lọc xuống service, priceTo không truyền -> null
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        Mockito.verify(examService).getExam(
                ArgumentMatchers.eq(List.of("JLPT", "BJT")),
                ArgumentMatchers.eq(List.of(1, 2)),
                ArgumentMatchers.eq(List.of("N3")),
                ArgumentMatchers.eq(50000.0),
                ArgumentMatchers.isNull(),
                captor.capture());
        Assertions.assertEquals(1, captor.getValue().getPageNumber());
        Assertions.assertEquals(5, captor.getValue().getPageSize());
    }

    @Test
    void getExam_invalidDifficulty_badRequest() throws Exception {
        // difficulty phải là số -> không ép kiểu được -> INVALID_REQUEST
        mockMvc.perform(MockMvcRequestBuilders.get("/exams").param("difficulty", "hard"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1006));
        Mockito.verifyNoInteractions(examService);
    }

    // ===================== GET /exams/detail/{examId} =====================

    @Test
    @WithMockUser
    void getExamDetail_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        ExamDetailResponse response = ExamDetailResponse.builder()
                .publicExamId(id)
                .title("JLPT N3 - Đề số 1")
                .examType("JLPT")
                .isPurchased(true)
                .totalQuestion(50L)
                .relatedExams(List.of(examResponse()))
                .build();
        Mockito.when(examService.getExamDetailInformation(id)).thenReturn(response);

        mockMvc.perform(MockMvcRequestBuilders.get("/exams/detail/{examId}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Chi tiết bài thi"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicExamId").value(id.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.isPurchased").value(true))
                .andExpect(MockMvcResultMatchers.jsonPath("data.totalQuestion").value(50))
                .andExpect(MockMvcResultMatchers.jsonPath("data.relatedExams[0].title").value("JLPT N3 - Đề số 1"));
    }

    @Test
    @WithMockUser
    void getExamDetail_examNotFound_notFound() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(examService.getExamDetailInformation(id))
                .thenThrow(new AppException(ErrorCode.EXAM_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.get("/exams/detail/{examId}", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(3000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.EXAM_NOT_FOUND.getMessage()));
    }

    @Test
    void getExamDetail_withoutLogin_unauthorized() throws Exception {
        // /exams/detail/** không nằm trong PUBLIC_GET_ENDPOINT -> bắt buộc đăng nhập
        mockMvc.perform(MockMvcRequestBuilders.get("/exams/detail/{examId}", UUID.randomUUID()))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(examService);
    }
}
