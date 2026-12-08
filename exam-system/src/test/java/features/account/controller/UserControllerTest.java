package features.account.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.features.account.dto.request.PasswordRequest;
import com.example.exam_system.features.account.dto.response.UserInforResponse;
import com.example.exam_system.features.account.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.dto.request.InstructorRequest;
import com.example.exam_system.features.account.dto.request.UserStatusRequest;
import com.example.exam_system.features.account.dto.response.AccountInfoResponse;
import com.example.exam_system.features.account.dto.response.InstructorSummaryResponse;
import com.example.exam_system.features.account.dto.response.UserResponse;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc// Giả lập gửi request đến api trong controller
// (addFilters = false) cấu hình bỏ qua lớp security
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc; // Gửi request giả lập

    @MockBean
    private UserService userService; // Giả lập output service trả về


    private UserInforResponse output;
    private UUID uuidUser;

    @BeforeEach
    void initData() {
        uuidUser = UUID.randomUUID();
        output = UserInforResponse.builder()
                .id(uuidUser)
                .fullName("Lê Trung Đức")
                .build();
    }

    @Test
    @WithMockUser
    void getMyInfo_validRequest_success() throws Exception {
        // Given: Dữ liệu đầu vào,ra -> giả lập kết quả service trả về
        Mockito.when(userService.getInformation()).thenReturn(output);

        //  When: Thực hiện hành động -> giả lập gọi API
        mockMvc.perform(MockMvcRequestBuilders.get("/user-info")
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                //.content(dataConvert))
                // tab Body trong Postman, dữ liệu body gửi http post
                // Với method get thì không cần

        // Then: Kết quả trả về
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("data.id").value(uuidUser.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.fullName").value("Lê Trung Đức"))
;
    }

    @Test
    @WithMockUser
    void getMyInfo_invalidRequest_success() throws Exception{
        // Given: Dữ liệu đầu vào, ra
        UUID uuid = UUID.randomUUID();
        UserInforResponse response = UserInforResponse.builder()
                .id(uuid)
                .fullName("Hà Văn Thắng")
                .build();

        // When: Quá trình test -> giả lập kêt quả service trả về
        Mockito.when(userService.getInformation()).thenReturn(response);
        // Note: nếu không khai báo trả về gì mặc định userService là null

        mockMvc.perform(MockMvcRequestBuilders.get("/user-info")
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                //.content(convert))

        // Then: Kết quả test
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("data.id").value(uuid.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.fullName").value("Hà Văn Thắng"))
        ;
    }

    @Test
    @WithMockUser
    void updatePassword_invalidNewPassword_badRequest() throws Exception{
        //Given: Chuẩn bị dữ liệu đầu vào, ra
        // Chỉ mật khẩu mới sai định dạng (< 8 ký tự, không có số) để @Valid trả đúng 1 lỗi PASSWORD_ISVALID.
        // oldPassword không bị validate ở DTO (service so khớp với mật khẩu trong DB).
        PasswordRequest password = PasswordRequest.builder()
                .oldPassword("OldPass123")
                .password("AAAa")
                .confirmPassword("AAAa1125")
                .build();

        ObjectMapper mapper = new ObjectMapper();
        String convert = mapper.writeValueAsString(password);

        // When: Quá trình viết test
        // 1. Giả lập gọi service
        // Method này không cần gọi đến service vì chưa đến service @Valid đã báo lỗi
        // Mockito.when(userService.updateUser(password));
        mockMvc.perform(MockMvcRequestBuilders.patch("/user-info")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(convert)) // Dữ liệu gửi kèm dạng body postman

        // Then: Kết quả đầu ra
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4007))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Mật khẩu phải có 8 ký tự, bao gồm cả chữ và số."))
        ;

        // Request bị chặn ở @Valid nên service không được gọi
        Mockito.verify(userService, Mockito.never()).updateUser(Mockito.any());
    }

    // ===================== GET /user-info =====================

    @Test
    void getMyInfo_withoutLogin_unauthorized() throws Exception {
        // Không có @WithMockUser -> security chặn, trả 401 từ CustomAuthenticationEntryPoint
        mockMvc.perform(MockMvcRequestBuilders.get("/user-info"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(2000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.UNAUTHORIZED.getMessage()));
        Mockito.verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser
    void getMyInfo_userNotFound_notFound() throws Exception {
        Mockito.when(userService.getInformation()).thenThrow(new AppException(ErrorCode.USER_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.get("/user-info"))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.USER_NOT_FOUND.getMessage()));
    }

    // ===================== PATCH /user-info =====================

    // Hàm tiện ích: gửi PATCH /user-info kèm body JSON
    private org.springframework.test.web.servlet.ResultActions patchUserInfo(PasswordRequest request) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.patch("/user-info")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(new ObjectMapper().writeValueAsString(request)));
    }

    @Test
    @WithMockUser
    void updateInfo_updateFullNameAndPassword_success() throws Exception {
        PasswordRequest request = PasswordRequest.builder()
                .fullName("Lê Trung Đức Mới")
                .oldPassword("OldPass123")
                .password("NewPass123")
                .confirmPassword("NewPass123")
                .build();
        UserInforResponse updated = UserInforResponse.builder()
                .id(uuidUser)
                .fullName("Lê Trung Đức Mới")
                .build();
        Mockito.when(userService.updateUser(ArgumentMatchers.any(PasswordRequest.class))).thenReturn(updated);

        patchUserInfo(request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Cập nhật thông tin thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.id").value(uuidUser.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.fullName").value("Lê Trung Đức Mới"));

        // Kiểm tra controller chuyển đúng dữ liệu body xuống service
        ArgumentCaptor<PasswordRequest> captor = ArgumentCaptor.forClass(PasswordRequest.class);
        Mockito.verify(userService).updateUser(captor.capture());
        org.junit.jupiter.api.Assertions.assertEquals("Lê Trung Đức Mới", captor.getValue().getFullName());
        org.junit.jupiter.api.Assertions.assertEquals("NewPass123", captor.getValue().getPassword());
    }

    @Test
    @WithMockUser
    void updateInfo_onlyFullName_success() throws Exception {
        // Chỉ đổi tên, không gửi mật khẩu -> @PasswordValidation bỏ qua giá trị null
        PasswordRequest request = PasswordRequest.builder().fullName("Tên Mới").build();
        Mockito.when(userService.updateUser(ArgumentMatchers.any(PasswordRequest.class)))
                .thenReturn(UserInforResponse.builder().id(uuidUser).fullName("Tên Mới").build());

        patchUserInfo(request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("data.fullName").value("Tên Mới"));
    }

    @Test
    @WithMockUser
    void updateInfo_invalidConfirmPassword_badRequest() throws Exception {
        PasswordRequest request = PasswordRequest.builder()
                .oldPassword("OldPass123")
                .password("NewPass123")
                .confirmPassword("abc") // sai định dạng
                .build();

        patchUserInfo(request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4007))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.CONFIRM_PASSWORD_ISVALID.getMessage()));
        Mockito.verify(userService, Mockito.never()).updateUser(Mockito.any());
    }

    @Test
    @WithMockUser
    void updateInfo_wrongOldPassword_badRequest() throws Exception {
        PasswordRequest request = PasswordRequest.builder()
                .oldPassword("WrongPass123")
                .password("NewPass123")
                .confirmPassword("NewPass123")
                .build();
        Mockito.when(userService.updateUser(ArgumentMatchers.any(PasswordRequest.class)))
                .thenThrow(new AppException(ErrorCode.PASSWORD_INVALID));

        patchUserInfo(request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4007))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.PASSWORD_INVALID.getMessage()));
    }

    @Test
    @WithMockUser
    void updateInfo_nothingToUpdate_badRequest() throws Exception {
        Mockito.when(userService.updateUser(ArgumentMatchers.any(PasswordRequest.class)))
                .thenThrow(new AppException(ErrorCode.UPDATE_INFO_EMPTY));

        patchUserInfo(new PasswordRequest())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4012))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.UPDATE_INFO_EMPTY.getMessage()));
    }

    @Test
    void updateInfo_withoutLogin_unauthorized() throws Exception {
        patchUserInfo(PasswordRequest.builder().fullName("Tên Mới").build())
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(userService);
    }

    // ===================== GET /instructors =====================

    @Test
    @WithMockUser
    void getInstructors_success() throws Exception {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        List<InstructorSummaryResponse> instructors = List.of(
                InstructorSummaryResponse.builder().publicInstructorId(id1).fullName("Cô Hà").avatar("ha.png").build(),
                InstructorSummaryResponse.builder().publicInstructorId(id2).fullName("Thầy Nam").avatar("nam.png").build());
        Mockito.when(userService.getInstructors()).thenReturn(instructors);

        mockMvc.perform(MockMvcRequestBuilders.get("/instructors"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách giảng viên"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.length()").value(2))
                .andExpect(MockMvcResultMatchers.jsonPath("data[0].publicInstructorId").value(id1.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data[0].fullName").value("Cô Hà"))
                .andExpect(MockMvcResultMatchers.jsonPath("data[1].avatar").value("nam.png"));
    }

    @Test
    @WithMockUser
    void getInstructors_emptyList_success() throws Exception {
        Mockito.when(userService.getInstructors()).thenReturn(List.of());

        mockMvc.perform(MockMvcRequestBuilders.get("/instructors"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("data").isArray())
                .andExpect(MockMvcResultMatchers.jsonPath("data.length()").value(0));
    }

    // ===================== POST /instructors (multipart) =====================

    private MockMultipartFile avatarPart() {
        return new MockMultipartFile("avatar", "avatar.png", MediaType.IMAGE_PNG_VALUE, new byte[]{1, 2, 3});
    }

    private MockMultipartFile informationPart(InstructorRequest request) throws Exception {
        // Part "information" phải gửi kèm Content-Type application/json để Spring đọc được thành object
        return new MockMultipartFile("information", "", MediaType.APPLICATION_JSON_VALUE,
                new ObjectMapper().writeValueAsBytes(request));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createInstructor_validRequest_success() throws Exception {
        InstructorRequest request = InstructorRequest.builder()
                .fullName("Cô Hà")
                .subtitle("Giảng viên JLPT")
                .bio("10 năm kinh nghiệm")
                .skill("N1")
                .build();

        mockMvc.perform(MockMvcRequestBuilders.multipart("/instructors")
                        .file(avatarPart())
                        .file(informationPart(request)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Create Success"))
                .andExpect(MockMvcResultMatchers.jsonPath("data").doesNotExist());

        // Kiểm tra file và thông tin được chuyển đúng xuống service
        ArgumentCaptor<MultipartFile> fileCaptor = ArgumentCaptor.forClass(MultipartFile.class);
        ArgumentCaptor<InstructorRequest> requestCaptor = ArgumentCaptor.forClass(InstructorRequest.class);
        Mockito.verify(userService).createInstructor(fileCaptor.capture(), requestCaptor.capture());
        org.junit.jupiter.api.Assertions.assertEquals("avatar.png", fileCaptor.getValue().getOriginalFilename());
        org.junit.jupiter.api.Assertions.assertEquals("Cô Hà", requestCaptor.getValue().getFullName());
        org.junit.jupiter.api.Assertions.assertEquals("N1", requestCaptor.getValue().getSkill());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createInstructor_missingAvatar_badRequest() throws Exception {
        // Thiếu part "avatar" -> MissingServletRequestPartException -> INVALID_REQUEST
        mockMvc.perform(MockMvcRequestBuilders.multipart("/instructors")
                        .file(informationPart(InstructorRequest.builder().fullName("Cô Hà").build())))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1006));
        Mockito.verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createInstructor_notMultipart_unsupportedMediaType() throws Exception {
        // Endpoint chỉ nhận multipart/form-data
        mockMvc.perform(MockMvcRequestBuilders.post("/instructors")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content("{\"fullName\":\"Cô Hà\"}"))
                .andExpect(MockMvcResultMatchers.status().isUnsupportedMediaType())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1008));
        Mockito.verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createInstructor_uploadFail_badRequest() throws Exception {
        Mockito.doThrow(new AppException(ErrorCode.CLOUDINARY_SERVICE_FAIL))
                .when(userService).createInstructor(ArgumentMatchers.any(), ArgumentMatchers.any());

        mockMvc.perform(MockMvcRequestBuilders.multipart("/instructors")
                        .file(avatarPart())
                        .file(informationPart(InstructorRequest.builder().fullName("Cô Hà").build())))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.CLOUDINARY_SERVICE_FAIL.getMessage()));
    }

    // ===================== PATCH /admin/users/{userId}/status =====================

    private org.springframework.test.web.servlet.ResultActions patchStatus(String userId, UserStatusRequest request) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.patch("/admin/users/{userId}/status", userId)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(new ObjectMapper().writeValueAsString(request)));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStatus_lockAccount_success() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(uuidUser)
                .fullName("Lê Trung Đức")
                .email("user@gmail.com")
                .createdAt(new Date())
                .status(false)
                .build();
        Mockito.when(userService.updateStatus(ArgumentMatchers.eq(uuidUser), ArgumentMatchers.any(UserStatusRequest.class)))
                .thenReturn(response);

        patchStatus(uuidUser.toString(), UserStatusRequest.builder().status(false).build())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Cập nhật trạng thái tài khoản thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.id").value(uuidUser.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.email").value("user@gmail.com"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.status").value(false));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStatus_nullStatus_badRequest() throws Exception {
        patchStatus(uuidUser.toString(), new UserStatusRequest())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4009))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.USER_STATUS_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStatus_invalidUuid_badRequest() throws Exception {
        // userId không phải UUID -> MethodArgumentTypeMismatchException -> INVALID_REQUEST
        patchStatus("abc-123", UserStatusRequest.builder().status(true).build())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1006));
        Mockito.verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStatus_userNotFound_notFound() throws Exception {
        Mockito.when(userService.updateStatus(ArgumentMatchers.any(UUID.class), ArgumentMatchers.any(UserStatusRequest.class)))
                .thenThrow(new AppException(ErrorCode.USER_NOT_FOUND));

        patchStatus(uuidUser.toString(), UserStatusRequest.builder().status(true).build())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.USER_NOT_FOUND.getMessage()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStatus_lockYourself_badRequest() throws Exception {
        Mockito.when(userService.updateStatus(ArgumentMatchers.any(UUID.class), ArgumentMatchers.any(UserStatusRequest.class)))
                .thenThrow(new AppException(ErrorCode.CANNOT_LOCK_YOURSELF));

        patchStatus(uuidUser.toString(), UserStatusRequest.builder().status(false).build())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4010))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.CANNOT_LOCK_YOURSELF.getMessage()));
    }

    @Test
    void updateStatus_withoutLogin_unauthorized() throws Exception {
        patchStatus(uuidUser.toString(), UserStatusRequest.builder().status(false).build())
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(userService);
    }

    // ===================== GET /admin/user-info =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAccountInfo_withFilterAndPaging_success() throws Exception {
        AccountInfoResponse account = AccountInfoResponse.builder()
                .id(uuidUser)
                .fullName("Lê Trung Đức")
                .email("user@gmail.com")
                .createdAt(new Date())
                .status(true)
                .build();
        Page<AccountInfoResponse> page = new PageImpl<>(List.of(account), PageRequest.of(1, 5), 6);
        Mockito.when(userService.getAccountInfo(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(MockMvcRequestBuilders.get("/admin/user-info")
                        .param("name", "Đức")
                        .param("status", "true")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách học viên"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].id").value(uuidUser.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].fullName").value("Lê Trung Đức"))
                // PageSerializationMode.VIA_DTO -> thông tin phân trang nằm trong "page"
                .andExpect(MockMvcResultMatchers.jsonPath("data.page.number").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("data.page.size").value(5))
                .andExpect(MockMvcResultMatchers.jsonPath("data.page.totalElements").value(6));

        // Kiểm tra tham số query được chuyển đúng xuống service
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        Mockito.verify(userService).getAccountInfo(ArgumentMatchers.eq("Đức"), ArgumentMatchers.eq(true), pageableCaptor.capture());
        org.junit.jupiter.api.Assertions.assertEquals(1, pageableCaptor.getValue().getPageNumber());
        org.junit.jupiter.api.Assertions.assertEquals(5, pageableCaptor.getValue().getPageSize());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAccountInfo_noFilter_passNullToService() throws Exception {
        Mockito.when(userService.getAccountInfo(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(MockMvcRequestBuilders.get("/admin/user-info"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("data.content.length()").value(0));

        // name, status không bắt buộc -> null
        Mockito.verify(userService).getAccountInfo(ArgumentMatchers.isNull(), ArgumentMatchers.isNull(), ArgumentMatchers.any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAccountInfo_invalidStatusParam_badRequest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/admin/user-info").param("status", "abc"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1006));
        Mockito.verifyNoInteractions(userService);
    }

    @Test
    void getAccountInfo_withoutLogin_unauthorized() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/admin/user-info"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(userService);
    }
}
