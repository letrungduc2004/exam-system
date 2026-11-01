package com.example.exam_system.features.news.dto.request;

import com.example.exam_system.features.account.entity.User;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateNewsCommentRequest {
    private UUID userId;
    private UUID publicNewsId;
    private String comment;
}
