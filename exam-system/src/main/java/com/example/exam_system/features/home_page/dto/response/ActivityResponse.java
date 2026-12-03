package com.example.exam_system.features.home_page.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityResponse {
    private String type; // NEW_USER | EXAM_SUBMITTED | NEW_ORDER | NEW_COMMENT
    private String actorName; // Người thực hiện
    private String description; // Mô tả hoạt động
    // NEW_USER, NEW_COMMENT chỉ lưu ngày nên giờ là 00:00
    private LocalDateTime time;
}
