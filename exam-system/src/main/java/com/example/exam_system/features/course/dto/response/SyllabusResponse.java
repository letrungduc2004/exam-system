package com.example.exam_system.features.course.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SyllabusResponse {
    // Syllabus
    private UUID publicSyllabusId;
    private String stageLabel; // Chặng 1, 2, 3
    private String syllabusTitle; // Nội dung chặng
    private String content; // Nội dung bài học theo chặng
}
