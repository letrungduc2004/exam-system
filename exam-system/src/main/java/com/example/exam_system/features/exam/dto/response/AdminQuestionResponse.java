package com.example.exam_system.features.exam.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminQuestionResponse {
    private Long questionId;
    private String content;
    private Double scoreWeight;
    private AdminExplanationResponse explanation;
    private List<AdminOptionResponse> options;

    // Dùng để mapping Question vào Part
    @JsonIgnore
    private Long partId;

    public AdminQuestionResponse(Long questionId, String content, Double scoreWeight, Long partId) {
        this.questionId = questionId;
        this.content = content;
        this.scoreWeight = scoreWeight;
        this.partId = partId;
    }
}
