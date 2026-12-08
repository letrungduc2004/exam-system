package features.account.service;

import com.example.exam_system.common.utils.cloudinary.CloudinaryFunction;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.dto.request.InstructorRequest;
import com.example.exam_system.features.account.dto.request.PasswordRequest;
import com.example.exam_system.features.account.dto.request.UserStatusRequest;
import com.example.exam_system.features.account.dto.response.UserInforResponse;
import com.example.exam_system.features.account.dto.response.UserResponse;
import com.example.exam_system.features.account.entity.Instructor;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.mapper.UserMapping;
import com.example.exam_system.features.account.repository.InstructorRepository;
import com.example.exam_system.features.account.repository.UserRepository;
import com.example.exam_system.features.account.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit test thuần Mockito cho UserService (không khởi động Spring context, không cần DB).
 * Bản chất: chuẩn bị kịch bản (GIVEN) → gọi code thật của service (WHEN) → kiểm tra kết quả mong đợi (THEN).
 * Repository / encoder là mock nên chỉ logic trong service được kiểm tra.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final String EMAIL = "duclth@gmail.com";

    @Mock private UserRepository userRepository;
    @Mock private InstructorRepository instructorRepository;
    @Mock private UserMapping userMapping;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CloudinaryFunction cloudinaryFunction;

    @InjectMocks
    private UserService userService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // Giả lập user đang đăng nhập (subject của JWT là email)
    private void loginAs(String email) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, null, List.of()));
    }

    private User user(String email) {
        return User.builder()
                .id(UUID.randomUUID())
                .email(email)
                .fullName("Tên Cũ")
                .password("encodedOldPassword")
                .build();
    }

    // ===================================================================
    @Nested
    class UpdateUser {

        @Test
        void updateUser_changePassword_success() {
            loginAs(EMAIL);
            User mockUser = user(EMAIL);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(mockUser));
            when(passwordEncoder.matches("OldPass123", "encodedOldPassword")).thenReturn(true);
            when(passwordEncoder.encode("NewPass123")).thenReturn("encodedNewPassword");

            userService.updateUser(PasswordRequest.builder()
                    .oldPassword("OldPass123").password("NewPass123").confirmPassword("NewPass123").build());

            assertThat(mockUser.getPassword()).isEqualTo("encodedNewPassword");
            assertThat(mockUser.getFullName()).isEqualTo("Tên Cũ");
        }

        @Test
        void updateUser_onlyFullName_normalizesSpacesAndKeepsPassword() {
            loginAs(EMAIL);
            User mockUser = user(EMAIL);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(mockUser));

            UserInforResponse response = userService.updateUser(
                    PasswordRequest.builder().fullName("  Lê   Trung Đức ").build());

            assertThat(mockUser.getFullName()).isEqualTo("Lê Trung Đức");
            assertThat(response.getFullName()).isEqualTo("Lê Trung Đức");
            assertThat(mockUser.getPassword()).isEqualTo("encodedOldPassword");
            verifyNoInteractions(passwordEncoder);
        }

        @Test
        void updateUser_emptyRequest_throwsUpdateInfoEmpty() {
            loginAs(EMAIL);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(EMAIL)));

            AppException ex = assertThrows(AppException.class,
                    () -> userService.updateUser(new PasswordRequest()));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.UPDATE_INFO_EMPTY);
        }

        @Test
        void updateUser_wrongOldPassword_throwsAndDoesNotChangeName() {
            loginAs(EMAIL);
            User mockUser = user(EMAIL);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(mockUser));
            when(passwordEncoder.matches("WrongOld", "encodedOldPassword")).thenReturn(false);

            AppException ex = assertThrows(AppException.class, () -> userService.updateUser(PasswordRequest.builder()
                    .fullName("Tên Mới")
                    .oldPassword("WrongOld").password("NewPass123").confirmPassword("NewPass123").build()));

            // Mật khẩu sai thì không được đổi tên nửa chừng
            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.PASSWORD_INVALID);
            assertThat(mockUser.getFullName()).isEqualTo("Tên Cũ");
            verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        void updateUser_confirmPasswordMismatch_throwsConfirmPassword() {
            loginAs(EMAIL);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(EMAIL)));
            when(passwordEncoder.matches("OldPass123", "encodedOldPassword")).thenReturn(true);

            AppException ex = assertThrows(AppException.class, () -> userService.updateUser(PasswordRequest.builder()
                    .oldPassword("OldPass123").password("NewPass123").confirmPassword("Other123").build()));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.CONFIRM_PASSWORD);
        }

        @Test
        void updateUser_missingConfirmPassword_throwsConfirmPasswordEmpty() {
            loginAs(EMAIL);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(EMAIL)));

            AppException ex = assertThrows(AppException.class, () -> userService.updateUser(PasswordRequest.builder()
                    .oldPassword("OldPass123").password("NewPass123").build()));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.CONFIRM_PASSWORD_EMPTY);
            verifyNoInteractions(passwordEncoder);
        }

        @Test
        void updateUser_blankFullName_throwsFullNameEmpty() {
            loginAs(EMAIL);
            User mockUser = user(EMAIL);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(mockUser));

            AppException ex = assertThrows(AppException.class,
                    () -> userService.updateUser(PasswordRequest.builder().fullName("   ").build()));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.FULLNAME_EMPTY);
            assertThat(mockUser.getFullName()).isEqualTo("Tên Cũ");
        }

        @Test
        void updateUser_fullNameTooLong_throwsFullNameTooLong() {
            loginAs(EMAIL);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(EMAIL)));

            AppException ex = assertThrows(AppException.class,
                    () -> userService.updateUser(PasswordRequest.builder().fullName("a".repeat(101)).build()));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.FULLNAME_TOO_LONG);
        }

        @Test
        void updateUser_userNotFound_throwsUserNotFound() {
            loginAs(EMAIL);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

            AppException ex = assertThrows(AppException.class,
                    () -> userService.updateUser(PasswordRequest.builder().fullName("Tên Mới").build()));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.USER_NOT_FOUND);
        }
    }

    // ===================================================================
    @Nested
    class UpdateStatus {

        @Test
        void updateStatus_adminLocksOtherUser_success() {
            loginAs("admin@gmail.com");
            UUID userId = UUID.randomUUID();
            User target = user(EMAIL);
            when(userRepository.findById(userId)).thenReturn(Optional.of(target));
            when(userMapping.toUserResponse(target)).thenReturn(UserResponse.builder().status(false).build());

            UserResponse response = userService.updateStatus(userId, new UserStatusRequest(false));

            assertThat(target.isStatus()).isFalse();
            assertThat(response.isStatus()).isFalse();
        }

        @Test
        void updateStatus_adminLocksHimself_throwsCannotLockYourself() {
            loginAs("admin@gmail.com");
            UUID adminId = UUID.randomUUID();
            User admin = user("admin@gmail.com");
            when(userRepository.findById(adminId)).thenReturn(Optional.of(admin));

            AppException ex = assertThrows(AppException.class,
                    () -> userService.updateStatus(adminId, new UserStatusRequest(false)));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.CANNOT_LOCK_YOURSELF);
            assertThat(admin.isStatus()).isTrue();
        }

        @Test
        void updateStatus_userNotFound_throwsUserNotFound() {
            UUID userId = UUID.randomUUID();
            when(userRepository.findById(userId)).thenReturn(Optional.empty());

            AppException ex = assertThrows(AppException.class,
                    () -> userService.updateStatus(userId, new UserStatusRequest(true)));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.USER_NOT_FOUND);
        }
    }

    // ===================================================================
    @Nested
    class Instructors {

        @Test
        void createInstructor_uploadsAvatarAndSaves() {
            MultipartFile avatar = mock(MultipartFile.class);
            InstructorRequest request = new InstructorRequest();
            Instructor mapped = new Instructor();
            when(cloudinaryFunction.uploadImage(avatar)).thenReturn("https://cdn/avatar.png");
            when(userMapping.toInstructor(request)).thenReturn(mapped);

            userService.createInstructor(avatar, request);

            assertThat(mapped.getAvatar()).isEqualTo("https://cdn/avatar.png");
            verify(instructorRepository).save(mapped);
        }

        @Test
        void findInstructorById_notFound_throwsInstructorNotFound() {
            when(instructorRepository.findById(99L)).thenReturn(Optional.empty());

            AppException ex = assertThrows(AppException.class, () -> userService.findInstructorById(99L));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INSTRUCTOR_NOT_FOUND);
            verify(userMapping, never()).toInstructorResponse(any());
        }
    }

    // ===================================================================
    @Nested
    class Dashboard {

        @Test
        void getNewUsersByDay_groupsByDateAndSkipsNull() {
            LocalDate d1 = LocalDate.of(2026, 12, 1);
            LocalDate d2 = LocalDate.of(2026, 12, 2);
            // Trộn java.sql.Date và java.util.Date để kiểm tra cả 2 nhánh chuyển đổi
            List<Date> dates = Arrays.asList(
                    java.sql.Date.valueOf(d1),
                    java.sql.Date.valueOf(d1),
                    Date.from(d2.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()),
                    null);
            when(userRepository.findNewUserDatesBetween(any(), any())).thenReturn(dates);

            Map<LocalDate, Long> result = userService.getNewUsersByDay(d1, d2.plusDays(1));

            assertThat(result).hasSize(2)
                    .containsEntry(d1, 2L)
                    .containsEntry(d2, 1L);
        }
    }
}
