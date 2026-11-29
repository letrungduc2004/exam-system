package com.example.exam_system.features.account.dto.request;

import com.example.exam_system.configuration.exception.validator.PasswordValidation;
import lombok.*;

/**
 * PATCH /user-info — cập nhật thông tin cá nhân.
 * - fullName: gửi lên thì đổi họ tên (không cần mật khẩu).
 * - oldPassword / password / confirmPassword: điền ít nhất 1 trường thì phải điền đủ cả 3 để đổi mật khẩu.
 * Bỏ trống toàn bộ mật khẩu = chỉ đổi họ tên.
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordRequest {
    private String fullName;

    private String oldPassword;

    @PasswordValidation(message = "PASSWORD_ISVALID")
    private String password;

    @PasswordValidation(message = "CONFIRM_PASSWORD_ISVALID")
    private String confirmPassword;
}
