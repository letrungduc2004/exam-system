package com.example.exam_system.features.account.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerifierOtpRequest {
    @NotEmpty(message = "EMAIL_EMPTY")
    @Email(message = "EMAIL_ISVALID")
    private String email;

    @NotEmpty(message = "OTP_EMPTY")
    private String otp;
}
