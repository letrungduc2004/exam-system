package features.courses.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.features.course.dto.request.CreateCourseRequest;
import com.example.exam_system.features.course.dto.response.CourseDetailResponse;
import com.example.exam_system.features.course.dto.response.CourseResponse;
import com.example.exam_system.features.course.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc // Kích hoạt request giả lập đến controller
public class CoursesControllerTest {

    @Autowired
    private MockMvc mockMvc; // Tạo request giả lập -> API

    @MockitoBean
    private CourseService courseService;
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
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].title").value("Khóa Nhật N3"))
        ;

    }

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
                .andExpect(MockMvcResultMatchers.jsonPath("data.type").value("JLPT"))
        ;
    }

}
