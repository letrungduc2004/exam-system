package com.example.exam_system.features.course.mapper;

import com.example.exam_system.features.course.dto.request.CreateCourseSyllabusRequest;
import com.example.exam_system.features.course.dto.request.CreateSyllabusRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseSyllabusRequest;
import com.example.exam_system.features.course.entity.CourseSyllabus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.ArrayList;
import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SyllabusMapping {
    CourseSyllabus toCourseSyllabus(CreateSyllabusRequest request);

    CourseSyllabus toCourseSyllabus(CreateCourseSyllabusRequest request);

    void updateCourseSyllabus(@MappingTarget CourseSyllabus syllabus, UpdateCourseSyllabusRequest request);
}
