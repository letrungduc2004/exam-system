package com.example.exam_system.features.course.mapper;

import com.example.exam_system.features.course.dto.request.CreateSyllabusRequest;
import com.example.exam_system.features.course.entity.CourseSyllabus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CreateSyllabusMapping {

    @Mapping(target = "title", source = "syllabusTitle")
    CourseSyllabus toCourseSyllabus(CreateSyllabusRequest request);
}
