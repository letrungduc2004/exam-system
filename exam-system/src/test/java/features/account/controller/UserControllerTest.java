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
}
