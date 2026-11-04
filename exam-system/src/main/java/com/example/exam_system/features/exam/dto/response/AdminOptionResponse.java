package com.example.exam_system.features.exam.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminOptionResponse {
    private Long optionId;
    private String content;
    private Boolean isCorrect;

    // Dùng để mapping Option vào Question
    @JsonIgnore
    private Long questionId;
}
