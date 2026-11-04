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
public class AdminExplanationResponse {
    private Long explanationId;
    private String explanation;

    // Dùng để mapping Explanation vào Question
    @JsonIgnore
    private Long questionId;
}
