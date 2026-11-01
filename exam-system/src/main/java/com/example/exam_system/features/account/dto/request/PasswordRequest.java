package com.example.exam_system.features.account.dto.request;

import com.example.exam_system.configuration.exception.validator.PasswordValidation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordRequest {
    @NotEmpty(message = "PASSWORD_EMPTY")
    @PasswordValidation(message = "PASSWORD_ISVALID")
    private String oldPassword;

    @NotEmpty(message = "PASSWORD_EMPTY")
    @PasswordValidation(message = "PASSWORD_ISVALID")
    private String password;

    @NotEmpty(message = "CONFIRM_PASSWORD_EMPTY")
    @PasswordValidation(message = "CONFIRM_PASSWORD_ISVALID")
    private String confirmPassword;
}
