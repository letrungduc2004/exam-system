package com.example.exam_system.features.account.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MailResponse {
    private String[] recipient;
    private String title;
    private String content;
}
