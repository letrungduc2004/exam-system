package features.courses.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.course.dto.request.CreateSaleCourseRequest;
import com.example.exam_system.features.course.dto.request.UpdateSaleCourseRequest;
import com.example.exam_system.features.course.dto.response.SaleDetailResponse;
import com.example.exam_system.features.course.dto.response.SaleResponse;
import com.example.exam_system.features.course.service.SaleCourseService;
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
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;
import java.util.UUID;

@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc // Kích hoạt request giả lập đến controller
public class SaleCourseControllerTest {

    @Autowired
    private MockMvc mockMvc; // Tạo request giả lập -> API

    @Autowired
    private ObjectMapper objectMapper; // Chuyển object -> JSON

    @MockBean
    private SaleCourseService saleCourseService; // Giả lập kết quả service trả về

    // ===================== Hàm tiện ích =====================

    private CreateSaleCourseRequest validCreateRequest() {
        return CreateSaleCourseRequest.builder()
                .userName("Lê Trung Đức")
                .phoneNumber("0912345678")
                .timeSale("Tối thứ 2 (19:00 - 21:00)")
                .publicCourseId(UUID.randomUUID())
                .description("Muốn học JLPT N3")
                .build();
    }

    private ResultActions postSale(CreateSaleCourseRequest request) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post("/sales")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(request)));
    }

    private ResultActions putSale(UUID salesId, UpdateSaleCourseRequest request) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.put("/sales/details/{salesId}", salesId)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(request)));
    }

    // ===================== POST /sales (public - khách đăng kí tư vấn) =====================

    @Test
    void createSale_validRequestWithoutLogin_success() throws Exception {
        // Given: Endpoint public -> khách chưa đăng nhập vẫn đăng kí được
        CreateSaleCourseRequest request = validCreateRequest();

        // When
        postSale(request)
                // Then
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã thêm nguời dùng đăng kí khóa học"))
                .andExpect(MockMvcResultMatchers.jsonPath("data").doesNotExist());

        // Kiểm tra dữ liệu được chuyển đúng xuống service
        ArgumentCaptor<CreateSaleCourseRequest> captor = ArgumentCaptor.forClass(CreateSaleCourseRequest.class);
        Mockito.verify(saleCourseService).saleCourseBatches(captor.capture());
        Assertions.assertEquals("Lê Trung Đức", captor.getValue().getUserName());
        Assertions.assertEquals("0912345678", captor.getValue().getPhoneNumber());
        Assertions.assertEquals(request.getPublicCourseId(), captor.getValue().getPublicCourseId());
    }

    @Test
    void createSale_emptyPhoneNumber_badRequest() throws Exception {
        CreateSaleCourseRequest request = validCreateRequest();
        request.setPhoneNumber("");

        postSale(request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.PHONE_NUMBER_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(saleCourseService);
    }

    @Test
    void createSale_missingCourseId_badRequest() throws Exception {
        CreateSaleCourseRequest request = validCreateRequest();
        request.setPublicCourseId(null);

        postSale(request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(saleCourseService);
    }

    @Test
    void createSale_courseNotFound_notFound() throws Exception {
        Mockito.doThrow(new AppException(ErrorCode.COURSES_NOT_FOUND))
                .when(saleCourseService).saleCourseBatches(ArgumentMatchers.any(CreateSaleCourseRequest.class));

        postSale(validCreateRequest())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_NOT_FOUND.getMessage()));
    }

    @Test
    void createSale_duplicated_badRequest() throws Exception {
        // Khách gửi đăng kí trùng -> service báo COURSES_SALES_DUPLICATED
        Mockito.doThrow(new AppException(ErrorCode.COURSES_SALES_DUPLICATED))
                .when(saleCourseService).saleCourseBatches(ArgumentMatchers.any(CreateSaleCourseRequest.class));

        postSale(validCreateRequest())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_SALES_DUPLICATED.getMessage()));
    }

    // ===================== GET /sales (danh sách khách cần tư vấn) =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void getSales_withFilterAndPaging_success() throws Exception {
        // Given
        UUID saleId = UUID.randomUUID();
        SaleResponse sale = SaleResponse.builder()
                .publicId(saleId)
                .coursesTitle("Khóa Nhật N3")
                .userName("Lê Trung Đức")
                .phoneNumber("0912345678")
                .saleStatus("PENDING")
                .build();
        Mockito.when(saleCourseService.getSaleInformation(ArgumentMatchers.eq("Đức"), ArgumentMatchers.eq("PENDING"),
                        ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sale), PageRequest.of(1, 5), 6));

        // When
        mockMvc.perform(MockMvcRequestBuilders.get("/sales")
                        .param("customerName", "Đức")
                        .param("status", "PENDING")
                        .param("page", "1")
                        .param("size", "5"))
                // Then: Page được serialize dạng VIA_DTO -> { content, page }
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách khách hàng cần tư vấn"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].publicId").value(saleId.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].userName").value("Lê Trung Đức"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.page.totalElements").value(6))
                .andExpect(MockMvcResultMatchers.jsonPath("data.page.number").value(1));

        // Kiểm tra tham số phân trang từ URL được chuyển đúng xuống service
        ArgumentCaptor<Pageable> pageCaptor = ArgumentCaptor.forClass(Pageable.class);
        Mockito.verify(saleCourseService).getSaleInformation(ArgumentMatchers.eq("Đức"), ArgumentMatchers.eq("PENDING"),
                pageCaptor.capture());
        Assertions.assertEquals(1, pageCaptor.getValue().getPageNumber());
        Assertions.assertEquals(5, pageCaptor.getValue().getPageSize());
    }

    @Test
    void getSales_withoutLogin_unauthorized() throws Exception {
        // GET /sales không nằm trong danh sách public -> chứa thông tin cá nhân khách hàng
        mockMvc.perform(MockMvcRequestBuilders.get("/sales"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(saleCourseService);
    }

    // ===================== GET /sales/details/{salesId} =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void getSaleDetail_validRequest_success() throws Exception {
        UUID saleId = UUID.randomUUID();
        SaleDetailResponse detail = SaleDetailResponse.builder()
                .publicId(saleId)
                .userName("Lê Trung Đức")
                .coursesTitle("Khóa Nhật N3")
                .saleStatus("PENDING")
                .description("Muốn học JLPT N3")
                .build();
        Mockito.when(saleCourseService.getSaleDetail(saleId)).thenReturn(detail);

        mockMvc.perform(MockMvcRequestBuilders.get("/sales/details/{salesId}", saleId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Chi tiết thông tin khách hàng cần tư vấn"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicId").value(saleId.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.coursesTitle").value("Khóa Nhật N3"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.description").value("Muốn học JLPT N3"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getSaleDetail_saleNotFound_notFound() throws Exception {
        UUID saleId = UUID.randomUUID();
        Mockito.when(saleCourseService.getSaleDetail(saleId)).thenThrow(new AppException(ErrorCode.SALE_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.get("/sales/details/{salesId}", saleId))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.SALE_NOT_FOUND.getMessage()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getSaleDetail_invalidUuid_badRequest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/sales/details/{salesId}", "abc"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(ErrorCode.INVALID_REQUEST.getCode()));
        Mockito.verifyNoInteractions(saleCourseService);
    }

    // ===================== PUT /sales/details/{salesId} =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateSale_validRequest_success() throws Exception {
        UUID saleId = UUID.randomUUID();
        UpdateSaleCourseRequest request = UpdateSaleCourseRequest.builder()
                .saleStatus("ENROLLED")
                .description("Đăng kí lớp tối")
                .saleInformation("Đã gọi lúc 19h, khách đồng ý")
                .build();

        putSale(saleId, request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Cập nhật thông tin tư vấn thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data").doesNotExist());

        ArgumentCaptor<UpdateSaleCourseRequest> captor = ArgumentCaptor.forClass(UpdateSaleCourseRequest.class);
        Mockito.verify(saleCourseService).updateSaleInformation(ArgumentMatchers.eq(saleId), captor.capture());
        Assertions.assertEquals("ENROLLED", captor.getValue().getSaleStatus());
        Assertions.assertEquals("Đã gọi lúc 19h, khách đồng ý", captor.getValue().getSaleInformation());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateSale_emptyStatus_badRequest() throws Exception {
        putSale(UUID.randomUUID(), UpdateSaleCourseRequest.builder().saleStatus("").build())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.SALE_STATUS_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(saleCourseService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateSale_invalidStatus_badRequest() throws Exception {
        // Trạng thái không thuộc PENDING/ENROLLED/CANCELLED -> service báo SALE_STATUS_INVALID
        Mockito.doThrow(new AppException(ErrorCode.SALE_STATUS_INVALID))
                .when(saleCourseService).updateSaleInformation(ArgumentMatchers.any(), ArgumentMatchers.any(UpdateSaleCourseRequest.class));

        putSale(UUID.randomUUID(), UpdateSaleCourseRequest.builder().saleStatus("DONE").build())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.SALE_STATUS_INVALID.getMessage()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateSale_saleNotFound_notFound() throws Exception {
        Mockito.doThrow(new AppException(ErrorCode.SALE_NOT_FOUND))
                .when(saleCourseService).updateSaleInformation(ArgumentMatchers.any(), ArgumentMatchers.any(UpdateSaleCourseRequest.class));

        putSale(UUID.randomUUID(), UpdateSaleCourseRequest.builder().saleStatus("CANCELLED").build())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.SALE_NOT_FOUND.getMessage()));
    }

    @Test
    void updateSale_withoutLogin_unauthorized() throws Exception {
        putSale(UUID.randomUUID(), UpdateSaleCourseRequest.builder().saleStatus("ENROLLED").build())
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(saleCourseService);
    }
}
