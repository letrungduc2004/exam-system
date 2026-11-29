package features.account.service;

import com.example.exam_system.features.account.dto.response.UserInforResponse;
import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.account.dto.request.PasswordRequest;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.repository.UserRepository;
import com.example.exam_system.features.account.service.UserService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = ExamSystemApplication.class)
//@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
// What I Learn:
    // Bản chất của việc viết test là chuẩn bị các kịch bản xảy ra và kiểm tra kịch bản đó có đúng mong đợi
    // Khi viết Unit Test thì bản chất test đang chạy trên chính code thật
    //
    @Autowired
    private UserService userService; // Service THẬT cần kiểm tra

    @MockitoBean
    private UserRepository userRepository; // Mock Database

    @MockitoBean
    private PasswordEncoder passwordEncoder; // Mock PasswordEncoder


    @Test
    @WithMockUser(username = "duclth")
    void updateUser_validMethod_success() throws Exception {
        // GIVEN: Chuẩn bị kịch bản test
        User mockUser = User.builder()
                .id(UUID.randomUUID())
                .userName("ductrung")
                .password("encodedOldPassword")
                .build();
        PasswordRequest request = PasswordRequest.builder()
                .oldPassword("OldPass123")
                .password("NewPass123")
                .confirmPassword("NewPass123")
                .build();

        // 1. Giả lập tìm thấy User theo username từ token
        Mockito.when(userRepository.findByUserName("duclth")).thenReturn(Optional.of(mockUser));
        Mockito.when(passwordEncoder.matches("OldPass123", "encodedOldPassword")).thenReturn(true);
        Mockito.when(passwordEncoder.encode("NewPass123")).thenReturn("encodedNewPassword");

        // WHEN: Gọi trực tiếp hàm Service
        userService.updateUser(request);
        // THEN: Kết quả test
        Assertions.assertThat("encodedNewPassword").isEqualTo(mockUser.getPassword());
    }

    @Test
    @WithMockUser
    void updateUser_invalidPasswordMethod_success() throws Exception{
        // GIVEN:
        User mockUser = User.builder()
                .id(UUID.randomUUID())
                .userName("ductrung")
                .password("encodedOldPassword")
                .build();
        PasswordRequest request = PasswordRequest.builder()
                .oldPassword("OldPass123")
                .password("NewPass123")
                .confirmPassword("NewPass123")
                .build();

        // When:
        Mockito.when(userRepository.findByUserName(ArgumentMatchers.anyString())).thenReturn(Optional.of(mockUser));
        Mockito.when(passwordEncoder.matches("OldPass123", "encodedOldPassword")).thenReturn(false);

        AppException app = assertThrows(AppException.class, () ->{
            userService.updateUser(request);
        });
        Assertions.assertThat(ErrorCode.PASSWORD_INVALID).isEqualTo(app.getErrorCode());
    }

    @Test
    @WithMockUser
    void updateUser_invalidPasswordConfirmMethod_success() throws Exception{
        // GIVEN:
        User mockUser = User.builder()
                .id(UUID.randomUUID())
                .userName("ductrung")
                .password("encodedOldPassword")
                .build();
        PasswordRequest request = PasswordRequest.builder()
                .oldPassword("OldPass123")
                .password("NewPass123")
                .confirmPassword("confirmPassword")
                .build();

        Mockito.when(userRepository.findByUserName(ArgumentMatchers.anyString())).thenReturn(Optional.of(mockUser));
        Mockito.when(passwordEncoder.matches("OldPass123", "encodedOldPassword")).thenReturn(true);

        AppException app = assertThrows(AppException.class, () ->{
            userService.updateUser(request);
        });
        Assertions.assertThat(app.getErrorCode()).isEqualTo(ErrorCode.CONFIRM_PASSWORD);
    }

    @Test
    @WithMockUser
    void updateUser_onlyFullName_success() {
        User mockUser = User.builder()
                .id(UUID.randomUUID())
                .userName("ductrung")
                .fullName("Tên Cũ")
                .password("encodedOldPassword")
                .build();
        PasswordRequest request = PasswordRequest.builder()
                .fullName("  Lê   Trung Đức ")
                .build();

        Mockito.when(userRepository.findByUserName(ArgumentMatchers.anyString())).thenReturn(Optional.of(mockUser));

        UserInforResponse response = userService.updateUser(request);

        Assertions.assertThat(mockUser.getFullName()).isEqualTo("Lê Trung Đức");
        Assertions.assertThat(response.getFullName()).isEqualTo("Lê Trung Đức");
        Assertions.assertThat(mockUser.getPassword()).isEqualTo("encodedOldPassword");
    }

    @Test
    @WithMockUser
    void updateUser_blankFullName_throws() {
        User mockUser = User.builder()
                .id(UUID.randomUUID())
                .userName("ductrung")
                .fullName("Tên Cũ")
                .build();
        PasswordRequest request = PasswordRequest.builder()
                .fullName("   ")
                .build();

        Mockito.when(userRepository.findByUserName(ArgumentMatchers.anyString())).thenReturn(Optional.of(mockUser));

        AppException app = assertThrows(AppException.class, () -> {
            userService.updateUser(request);
        });
        Assertions.assertThat(app.getErrorCode()).isEqualTo(ErrorCode.FULLNAME_EMPTY);
        Assertions.assertThat(mockUser.getFullName()).isEqualTo("Tên Cũ");
    }
}
