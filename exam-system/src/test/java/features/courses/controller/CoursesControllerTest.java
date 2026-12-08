package features.courses.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.course.dto.request.CreateCourseBatchesRequest;
import com.example.exam_system.features.course.dto.request.CreateCourseRequest;
import com.example.exam_system.features.course.dto.request.CreateCourseSyllabusRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseBatchesRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseSyllabusRequest;
import com.example.exam_system.features.course.dto.response.CourseBatchesResponse;
import com.example.exam_system.features.course.dto.response.CourseDetailResponse;
import com.example.exam_system.features.course.dto.response.CourseFieldResponse;
import com.example.exam_system.features.course.dto.response.CourseResponse;
import com.example.exam_system.features.course.dto.response.SyllabusResponse;
import com.example.exam_system.features.course.service.CourseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc // Kích hoạt request giả lập đến controller
public class CoursesControllerTest {

    @Autowired
    private MockMvc mockMvc; // Tạo request giả lập -> API

    @Autowired
    private ObjectMapper objectMapper; // Chuyển object -> JSON (dùng cấu hình Jackson của Spring)

    @MockBean
    private CourseService courseService; // Giả lập kết quả service trả về

    private UUID uuid;
    private List<CourseResponse> courses;

    @BeforeEach
    void initData() {
        uuid = UUID.randomUUID();
        CourseResponse cs1 = CourseResponse.builder()
                .publicCourseId(uuid)
                .title("Khóa Nhật N3") // Tên khóa học
                .type("JLPT") // loại
                .evaluate(6.5)
                .userCount("1200")
                .teacherName("Cô Hà")
                .build();

        CourseResponse cs2 = CourseResponse.builder()
                .publicCourseId(uuid)
                .title("Khóa Nhật N2") // Tên khóa học
                .type("JLPT") // loại
                .evaluate(7.5)
                .userCount("6200")
                .teacherName("Cô Trà")
                .build();
        courses = new ArrayList<>();
        courses.add(cs1);
        courses.add(cs2);
    }

    // ===================== Dữ liệu mẫu dùng chung =====================

    private CreateCourseRequest validCreateCourseRequest() {
        return CreateCourseRequest.builder()
                .title("Khóa Nhật N3")
                .type("JLPT")
                .start(new Date())
                .schedule("Thứ 2, 4, 6")
                .timeSlot("19:30 - 21:30")
                .size(30L)
                .price(1500000.0)
                .publicInstructorId(UUID.randomUUID())
                .build();
    }

    private UpdateCourseRequest validUpdateCourseRequest() {
        return UpdateCourseRequest.builder()
                .title("Khóa Nhật N2")
                .type("JLPT")
                .start(new Date())
                .schedule("Thứ 3, 5, 7")
                .timeSlot("18:00 - 20:00")
                .size(25L)
                .price(2000000.0)
                .publicInstructorId(UUID.randomUUID())
                .build();
    }

    private CreateCourseBatchesRequest validCreateBatchesRequest() {
        return CreateCourseBatchesRequest.builder()
                .publicCourseId(UUID.randomUUID())
                .title("Lớp N3 - K15")
                .start(new Date())
                .schedule("Tối 3,5,7 - (19:30 - 21:30)")
                .maxSize(30L)
                .currentSize(0L)
                .build();
    }

    private UpdateCourseBatchesRequest validUpdateBatchesRequest() {
        return UpdateCourseBatchesRequest.builder()
                .title("Lớp N3 - K16")
                .start(new Date())
                .schedule("Tối 2,4,6 - (19:30 - 21:30)")
                .maxSize(30L)
                .currentSize(10L)
                .build();
    }

    private CreateCourseSyllabusRequest validCreateSyllabusRequest() {
        return CreateCourseSyllabusRequest.builder()
                .publicCourseId(UUID.randomUUID())
                .stageLabel("Chặng 1")
                .title("Nhập môn")
                .content("Bảng chữ cái Hiragana")
                .build();
    }

    private UpdateCourseSyllabusRequest validUpdateSyllabusRequest() {
        return UpdateCourseSyllabusRequest.builder()
                .stageLabel("Chặng 2")
                .title("Ngữ pháp cơ bản")
                .content("Mẫu câu N5")
                .build();
    }

    private CourseBatchesResponse batchesResponse(UUID id) {
        return new CourseBatchesResponse(id, "Lớp N3 - K15", new Date(), "Tối 3,5,7", 30L, 5L);
    }

    // Part "img" của request multipart
    private MockMultipartFile imgPart() {
        return new MockMultipartFile("img", "course.png", MediaType.IMAGE_PNG_VALUE, new byte[]{1, 2, 3});
    }

    // Part "course" phải gửi kèm Content-Type application/json để Spring đọc được thành object
    private MockMultipartFile coursePart(Object request) throws Exception {
        return new MockMultipartFile("course", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(request));
    }

    // ===================== GET /courses =====================

    @Test
    @WithMockUser
    void getCourse_validSuccess_request() throws Exception {
        // GIVEN: Chuẩn bị dữ liệu đầu vào, ra
        // ArgumentMatchers.anyString(): Chỉ khớp với String khác null
        Mockito.when(courseService.getCourse(ArgumentMatchers.anyString(), ArgumentMatchers.anyString()))
                .thenReturn(courses);

        // WHEN: Quá trình chạy test
        mockMvc.perform(MockMvcRequestBuilders.get("/courses")
                        .param("title", "Khóa Nhật N3")
                        .param("type", "JLPT")
                        .contentType(MediaType.APPLICATION_JSON_VALUE))

                // THEN: Kết quả sau khi test
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("danh sách khóa học"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()").value(2))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].title").value("Khóa Nhật N3"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[1].teacherName").value("Cô Trà"));

        Mockito.verify(courseService).getCourse("Khóa Nhật N3", "JLPT");
    }

    @Test
    void getCourse_withoutParamsAndLogin_success() throws Exception {
        // Endpoint public: không cần đăng nhập, không truyền tham số -> service nhận null
        Mockito.when(courseService.getCourse(ArgumentMatchers.isNull(), ArgumentMatchers.isNull()))
                .thenReturn(courses);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()").value(2));

        Mockito.verify(courseService).getCourse(null, null);
    }

    // ===================== GET /home-page =====================

    @Test
    void getFieldCourse_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        CourseFieldResponse field = new CourseFieldResponse(id, "Khóa BJT", "BJT", 0.0, 8.0, 2000L, "Thầy Nam", "BJT J1");
        Mockito.when(courseService.getFieldCourse("BJT")).thenReturn(List.of(field));

        mockMvc.perform(MockMvcRequestBuilders.get("/home-page").param("type", "BJT"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                // Endpoint không set message -> APIResponse bỏ qua field null
                .andExpect(MockMvcResultMatchers.jsonPath("message").doesNotExist())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].publicCourseId").value(id.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].title").value("Khóa BJT"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].userCount").value("2k"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].teacherName").value("Thầy Nam"));
    }

    // ===================== GET /courses-detail/{publicCourseId} =====================

    @Test
    @WithMockUser
    void getCourseDetail_validRequest_success() throws Exception {
        // Given: Dữ liệu đầu vào, ra
        UUID publicCourseId = UUID.randomUUID();
        CourseDetailResponse course = CourseDetailResponse.builder()
                .title("Khóa học N5")
                .type("JLPT")
                .build();
        Mockito.when(courseService.getCourseDetail(publicCourseId)).thenReturn(course);

        // When: Quá trình test
        mockMvc.perform(MockMvcRequestBuilders.get("/courses-detail/{publicCourseId}", publicCourseId)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))

                // Then: Kết quả test
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("chi tiết khóa học"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.title").value("Khóa học N5"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.type").value("JLPT"));
    }

    @Test
    void getCourseDetail_courseNotFound_notFound() throws Exception {
        UUID publicCourseId = UUID.randomUUID();
        Mockito.when(courseService.getCourseDetail(publicCourseId))
                .thenThrow(new AppException(ErrorCode.COURSES_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.get("/courses-detail/{publicCourseId}", publicCourseId))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_NOT_FOUND.getMessage()));
    }

    @Test
    void getCourseDetail_invalidUuid_badRequest() throws Exception {
        // publicCourseId không phải UUID -> MethodArgumentTypeMismatchException -> INVALID_REQUEST
        mockMvc.perform(MockMvcRequestBuilders.get("/courses-detail/{publicCourseId}", "abc-123"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(ErrorCode.INVALID_REQUEST.getCode()));
        Mockito.verifyNoInteractions(courseService);
    }

    // ===================== POST /courses (multipart) =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCourse_validRequest_success() throws Exception {
        CreateCourseRequest request = validCreateCourseRequest();

        mockMvc.perform(MockMvcRequestBuilders.multipart("/courses")
                        .file(imgPart())
                        .file(coursePart(request)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Tạo khóa học thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data").doesNotExist());

        // Kiểm tra ảnh và thông tin khóa học được chuyển đúng xuống service
        ArgumentCaptor<MultipartFile> fileCaptor = ArgumentCaptor.forClass(MultipartFile.class);
        ArgumentCaptor<CreateCourseRequest> requestCaptor = ArgumentCaptor.forClass(CreateCourseRequest.class);
        Mockito.verify(courseService).createCourse(fileCaptor.capture(), requestCaptor.capture());
        Assertions.assertEquals("course.png", fileCaptor.getValue().getOriginalFilename());
        Assertions.assertEquals("Khóa Nhật N3", requestCaptor.getValue().getTitle());
        Assertions.assertEquals("JLPT", requestCaptor.getValue().getType());
        Assertions.assertEquals(30L, requestCaptor.getValue().getSize());
        Assertions.assertEquals(request.getPublicInstructorId(), requestCaptor.getValue().getPublicInstructorId());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCourse_missingImg_badRequest() throws Exception {
        // Thiếu part "img" -> MissingServletRequestPartException -> INVALID_REQUEST
        mockMvc.perform(MockMvcRequestBuilders.multipart("/courses")
                        .file(coursePart(validCreateCourseRequest())))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(ErrorCode.INVALID_REQUEST.getCode()));
        Mockito.verifyNoInteractions(courseService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCourse_blankTitle_badRequest() throws Exception {
        CreateCourseRequest request = validCreateCourseRequest();
        request.setTitle("   ");

        mockMvc.perform(MockMvcRequestBuilders.multipart("/courses")
                        .file(imgPart())
                        .file(coursePart(request)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_TITLE_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(courseService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCourse_duplicatedTitle_badRequest() throws Exception {
        Mockito.doThrow(new AppException(ErrorCode.COURSES_TITLE_DUPLICATED))
                .when(courseService).createCourse(ArgumentMatchers.any(), ArgumentMatchers.any(CreateCourseRequest.class));

        mockMvc.perform(MockMvcRequestBuilders.multipart("/courses")
                        .file(imgPart())
                        .file(coursePart(validCreateCourseRequest())))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_TITLE_DUPLICATED.getMessage()));
    }

    @Test
    void createCourse_withoutLogin_unauthorized() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.multipart("/courses")
                        .file(imgPart())
                        .file(coursePart(validCreateCourseRequest())))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(courseService);
    }

    // ===================== PUT /courses/{publicCourseId} (multipart) =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateCourse_withImg_success() throws Exception {
        UUID publicCourseId = UUID.randomUUID();
        CourseDetailResponse updated = CourseDetailResponse.builder()
                .publicCourseId(publicCourseId)
                .title("Khóa Nhật N2")
                .type("JLPT")
                .build();
        Mockito.when(courseService.updateCourse(ArgumentMatchers.eq(publicCourseId), ArgumentMatchers.any(),
                ArgumentMatchers.any(UpdateCourseRequest.class))).thenReturn(updated);

        mockMvc.perform(MockMvcRequestBuilders.multipart(HttpMethod.PUT, "/courses/{publicCourseId}", publicCourseId)
                        .file(imgPart())
                        .file(coursePart(validUpdateCourseRequest())))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Cập nhật khóa học thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicCourseId").value(publicCourseId.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.title").value("Khóa Nhật N2"));

        ArgumentCaptor<MultipartFile> fileCaptor = ArgumentCaptor.forClass(MultipartFile.class);
        Mockito.verify(courseService).updateCourse(ArgumentMatchers.eq(publicCourseId), fileCaptor.capture(),
                ArgumentMatchers.any(UpdateCourseRequest.class));
        Assertions.assertEquals("course.png", fileCaptor.getValue().getOriginalFilename());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateCourse_withoutImg_passNullImg() throws Exception {
        // img là tùy chọn -> không gửi thì service nhận null
        UUID publicCourseId = UUID.randomUUID();
        Mockito.when(courseService.updateCourse(ArgumentMatchers.eq(publicCourseId), ArgumentMatchers.isNull(),
                ArgumentMatchers.any(UpdateCourseRequest.class)))
                .thenReturn(CourseDetailResponse.builder().title("Khóa Nhật N2").build());

        mockMvc.perform(MockMvcRequestBuilders.multipart(HttpMethod.PUT, "/courses/{publicCourseId}", publicCourseId)
                        .file(coursePart(validUpdateCourseRequest())))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("data.title").value("Khóa Nhật N2"));

        Mockito.verify(courseService).updateCourse(ArgumentMatchers.eq(publicCourseId), ArgumentMatchers.isNull(),
                ArgumentMatchers.any(UpdateCourseRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateCourse_courseNotFound_notFound() throws Exception {
        Mockito.when(courseService.updateCourse(ArgumentMatchers.any(), ArgumentMatchers.any(),
                        ArgumentMatchers.any(UpdateCourseRequest.class)))
                .thenThrow(new AppException(ErrorCode.COURSES_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.multipart(HttpMethod.PUT, "/courses/{publicCourseId}", UUID.randomUUID())
                        .file(coursePart(validUpdateCourseRequest())))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_NOT_FOUND.getMessage()));
    }

    // ===================== DELETE /course/{publicCourseId} =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCourse_validRequest_success() throws Exception {
        UUID publicCourseId = UUID.randomUUID();

        mockMvc.perform(MockMvcRequestBuilders.delete("/course/{publicCourseId}", publicCourseId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Xóa khóa học thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data").doesNotExist());

        Mockito.verify(courseService).deleteCourse(publicCourseId);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCourse_courseNotFound_notFound() throws Exception {
        UUID publicCourseId = UUID.randomUUID();
        Mockito.doThrow(new AppException(ErrorCode.COURSES_NOT_FOUND)).when(courseService).deleteCourse(publicCourseId);

        mockMvc.perform(MockMvcRequestBuilders.delete("/course/{publicCourseId}", publicCourseId))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_NOT_FOUND.getMessage()));
    }

    // ===================== GET /course-batches =====================

    @Test
    @WithMockUser
    void getBatches_validRequest_success() throws Exception {
        UUID publicCourseId = UUID.randomUUID();
        UUID batchesId = UUID.randomUUID();
        Mockito.when(courseService.getBatches(publicCourseId)).thenReturn(List.of(batchesResponse(batchesId)));

        mockMvc.perform(MockMvcRequestBuilders.get("/course-batches").param("publicCourseId", publicCourseId.toString()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách lớp khai giảng"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].publicBatchesId").value(batchesId.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].batchesTitle").value("Lớp N3 - K15"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].maxSize").value(30))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].currentSize").value(5));
    }

    @Test
    @WithMockUser
    void getBatches_missingPublicCourseId_badRequest() throws Exception {
        // Thiếu @RequestParam bắt buộc -> MissingServletRequestParameterException -> INVALID_REQUEST
        mockMvc.perform(MockMvcRequestBuilders.get("/course-batches"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(ErrorCode.INVALID_REQUEST.getCode()));
        Mockito.verifyNoInteractions(courseService);
    }

    // ===================== POST /course-batches =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void createBatches_validRequest_success() throws Exception {
        UUID batchesId = UUID.randomUUID();
        CreateCourseBatchesRequest request = validCreateBatchesRequest();
        Mockito.when(courseService.createBatches(ArgumentMatchers.any(CreateCourseBatchesRequest.class)))
                .thenReturn(batchesResponse(batchesId));

        mockMvc.perform(MockMvcRequestBuilders.post("/course-batches")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Thêm lớp khai giảng thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicBatchesId").value(batchesId.toString()));

        ArgumentCaptor<CreateCourseBatchesRequest> captor = ArgumentCaptor.forClass(CreateCourseBatchesRequest.class);
        Mockito.verify(courseService).createBatches(captor.capture());
        Assertions.assertEquals(request.getPublicCourseId(), captor.getValue().getPublicCourseId());
        Assertions.assertEquals("Lớp N3 - K15", captor.getValue().getTitle());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createBatches_missingCourseId_badRequest() throws Exception {
        CreateCourseBatchesRequest request = validCreateBatchesRequest();
        request.setPublicCourseId(null);

        mockMvc.perform(MockMvcRequestBuilders.post("/course-batches")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(courseService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createBatches_courseNotFound_notFound() throws Exception {
        Mockito.when(courseService.createBatches(ArgumentMatchers.any(CreateCourseBatchesRequest.class)))
                .thenThrow(new AppException(ErrorCode.COURSES_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.post("/course-batches")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(validCreateBatchesRequest())))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_NOT_FOUND.getMessage()));
    }

    // ===================== PUT /course-batches/{publicBatchesId} =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateBatches_validRequest_success() throws Exception {
        UUID batchesId = UUID.randomUUID();
        Mockito.when(courseService.updateBatches(ArgumentMatchers.eq(batchesId), ArgumentMatchers.any(UpdateCourseBatchesRequest.class)))
                .thenReturn(batchesResponse(batchesId));

        mockMvc.perform(MockMvcRequestBuilders.put("/course-batches/{publicBatchesId}", batchesId)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(validUpdateBatchesRequest())))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Cập nhật lớp khai giảng thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicBatchesId").value(batchesId.toString()));

        ArgumentCaptor<UpdateCourseBatchesRequest> captor = ArgumentCaptor.forClass(UpdateCourseBatchesRequest.class);
        Mockito.verify(courseService).updateBatches(ArgumentMatchers.eq(batchesId), captor.capture());
        Assertions.assertEquals("Lớp N3 - K16", captor.getValue().getTitle());
        Assertions.assertEquals(10L, captor.getValue().getCurrentSize());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateBatches_batchesNotFound_notFound() throws Exception {
        Mockito.when(courseService.updateBatches(ArgumentMatchers.any(), ArgumentMatchers.any(UpdateCourseBatchesRequest.class)))
                .thenThrow(new AppException(ErrorCode.COURSES_BATCHES_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.put("/course-batches/{publicBatchesId}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(validUpdateBatchesRequest())))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_BATCHES_NOT_FOUND.getMessage()));
    }

    // ===================== DELETE /course-batches/{publicBatchesId} =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteBatches_validRequest_success() throws Exception {
        UUID batchesId = UUID.randomUUID();

        mockMvc.perform(MockMvcRequestBuilders.delete("/course-batches/{publicBatchesId}", batchesId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Xóa lớp khai giảng thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data").doesNotExist());

        Mockito.verify(courseService).deleteBatches(batchesId);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteBatches_batchesNotFound_notFound() throws Exception {
        UUID batchesId = UUID.randomUUID();
        Mockito.doThrow(new AppException(ErrorCode.COURSES_BATCHES_NOT_FOUND)).when(courseService).deleteBatches(batchesId);

        mockMvc.perform(MockMvcRequestBuilders.delete("/course-batches/{publicBatchesId}", batchesId))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_BATCHES_NOT_FOUND.getMessage()));
    }

    // ===================== POST /course-syllabus =====================

    // Hàm tiện ích: gửi POST /course-syllabus kèm body JSON
    private ResultActions postSyllabus(CreateCourseSyllabusRequest request) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post("/course-syllabus")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(request)));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createSyllabus_validRequest_success() throws Exception {
        UUID syllabusId = UUID.randomUUID();
        CreateCourseSyllabusRequest request = validCreateSyllabusRequest();
        SyllabusResponse response = SyllabusResponse.builder()
                .publicSyllabusId(syllabusId)
                .stageLabel("Chặng 1")
                .syllabusTitle("Nhập môn")
                .content("Bảng chữ cái Hiragana")
                .build();
        Mockito.when(courseService.createSyllabus(ArgumentMatchers.any(CreateCourseSyllabusRequest.class))).thenReturn(response);

        postSyllabus(request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Thêm lộ trình thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicSyllabusId").value(syllabusId.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.stageLabel").value("Chặng 1"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.syllabusTitle").value("Nhập môn"));

        ArgumentCaptor<CreateCourseSyllabusRequest> captor = ArgumentCaptor.forClass(CreateCourseSyllabusRequest.class);
        Mockito.verify(courseService).createSyllabus(captor.capture());
        Assertions.assertEquals(request.getPublicCourseId(), captor.getValue().getPublicCourseId());
        Assertions.assertEquals("Bảng chữ cái Hiragana", captor.getValue().getContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createSyllabus_blankStageLabel_badRequest() throws Exception {
        CreateCourseSyllabusRequest request = validCreateSyllabusRequest();
        request.setStageLabel(" ");

        postSyllabus(request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_SYLLABUS_STAGE_LABEL_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(courseService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createSyllabus_courseNotFound_notFound() throws Exception {
        Mockito.when(courseService.createSyllabus(ArgumentMatchers.any(CreateCourseSyllabusRequest.class)))
                .thenThrow(new AppException(ErrorCode.COURSES_NOT_FOUND));

        postSyllabus(validCreateSyllabusRequest())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_NOT_FOUND.getMessage()));
    }

    // ===================== PUT /course-syllabus/{publicSyllabusId} =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateSyllabus_validRequest_success() throws Exception {
        UUID syllabusId = UUID.randomUUID();
        SyllabusResponse response = SyllabusResponse.builder()
                .publicSyllabusId(syllabusId)
                .stageLabel("Chặng 2")
                .syllabusTitle("Ngữ pháp cơ bản")
                .content("Mẫu câu N5")
                .build();
        Mockito.when(courseService.updateSyllabus(ArgumentMatchers.eq(syllabusId), ArgumentMatchers.any(UpdateCourseSyllabusRequest.class)))
                .thenReturn(response);

        mockMvc.perform(MockMvcRequestBuilders.put("/course-syllabus/{publicSyllabusId}", syllabusId)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(validUpdateSyllabusRequest())))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Cập nhật lộ trình thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.stageLabel").value("Chặng 2"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content").value("Mẫu câu N5"));

        Mockito.verify(courseService).updateSyllabus(ArgumentMatchers.eq(syllabusId), ArgumentMatchers.any(UpdateCourseSyllabusRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateSyllabus_syllabusNotFound_notFound() throws Exception {
        Mockito.when(courseService.updateSyllabus(ArgumentMatchers.any(), ArgumentMatchers.any(UpdateCourseSyllabusRequest.class)))
                .thenThrow(new AppException(ErrorCode.COURSES_SYLLABUS_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.put("/course-syllabus/{publicSyllabusId}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(validUpdateSyllabusRequest())))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_SYLLABUS_NOT_FOUND.getMessage()));
    }

    // ===================== DELETE /course-syllabus/{publicSyllabusId} =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteSyllabus_validRequest_success() throws Exception {
        UUID syllabusId = UUID.randomUUID();

        mockMvc.perform(MockMvcRequestBuilders.delete("/course-syllabus/{publicSyllabusId}", syllabusId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Xóa lộ trình thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data").doesNotExist());

        Mockito.verify(courseService).deleteSyllabus(syllabusId);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteSyllabus_syllabusNotFound_notFound() throws Exception {
        UUID syllabusId = UUID.randomUUID();
        Mockito.doThrow(new AppException(ErrorCode.COURSES_SYLLABUS_NOT_FOUND)).when(courseService).deleteSyllabus(syllabusId);

        mockMvc.perform(MockMvcRequestBuilders.delete("/course-syllabus/{publicSyllabusId}", syllabusId))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COURSES_SYLLABUS_NOT_FOUND.getMessage()));
    }
}
