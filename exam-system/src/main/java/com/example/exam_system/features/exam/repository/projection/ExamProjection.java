package com.example.exam_system.features.exam.repository.projection;

import java.util.UUID;

public interface ExamProjection {
    UUID getPublicExamId();
    String getTitle();
    String getExamType();
    Integer getDuration();
    String getLevel();
    Integer getDifficulty();
    Double getPrice();
    String getDiscription();
    Double getStart();
    Long getUserCount();
    Boolean getIsActive();
}
