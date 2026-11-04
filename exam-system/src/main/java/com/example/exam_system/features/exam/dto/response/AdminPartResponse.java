package com.example.exam_system.features.exam.dto.response;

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
public class AdminPartResponse {
    private Long partId;
    private String name;
    private Integer duration;
    private List<AdminQuestionResponse> questions;

    public AdminPartResponse(Long partId, String name, Integer duration) {
        this.partId = partId;
        this.name = name;
        this.duration = duration;
    }
}
