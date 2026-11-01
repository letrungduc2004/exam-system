package com.example.exam_system.features.course.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SyllabusResponse {
    // Syllabus
    private String stageLabel;
    private String syllabusTitle;
    private String content;
}
