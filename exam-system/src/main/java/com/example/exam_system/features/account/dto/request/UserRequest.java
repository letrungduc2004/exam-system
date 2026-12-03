package com.example.exam_system.features.account.dto.request;

import com.example.exam_system.config.exception.validator.PasswordValidation;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequest {



    @NotEmpty(message = "PASSWORD_EMPTY")
    @PasswordValidation(message = "PASSWORD_ISVALID")
    private String password;
}
