package com.example.exam_system.features.exam.mapper;

import com.example.exam_system.features.exam.dto.request.*;
import com.example.exam_system.features.exam.entity.*;
import org.mapstruct.*;

// ADMIN: Mapping request cập nhật vào entity đã load (chỉ các field được phép sửa)
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ExamUpdateMapping {

    // examType, level xử lý riêng ở service (BJT bắt buộc level = null)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "examType", ignore = true)
    @Mapping(target = "level", ignore = true)
    @Mapping(target = "duration", ignore = true)
    @Mapping(target = "examParts", ignore = true)
    void toUpdateExam(@MappingTarget Exam exam, UpdateExamRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "questions", ignore = true)
    void toUpdatePart(@MappingTarget ExamPart part, UpdatePartRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "options", ignore = true)
    void toUpdateQuestion(@MappingTarget Question question, UpdateQuestionRequest request);

    @Mapping(target = "id", ignore = true)
    void toUpdateOption(@MappingTarget Option option, UpdateOptionRequest request);
}
