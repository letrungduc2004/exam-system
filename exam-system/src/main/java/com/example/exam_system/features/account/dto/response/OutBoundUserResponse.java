package com.example.exam_system.features.account.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OutBoundUserResponse {
    // "sub" của tài khoản Google: định danh cố định, không đổi kể cả khi user đổi email
    String id;
    String email;

    @JsonProperty("verified_email")
    Boolean verifiedEmail;

    String name; // Đức Lê Trung

    @JsonProperty("given_name")
    String givenName; // Đức

    @JsonProperty("family_name")
    String familyName; // Lê Trung

    String picture; // Lê Trung
}
