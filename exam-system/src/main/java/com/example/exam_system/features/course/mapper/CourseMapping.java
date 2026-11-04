package com.example.exam_system.features.course.mapper;

import com.example.exam_system.features.course.dto.request.CreateCourseRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseRequest;
import com.example.exam_system.features.course.entity.Course;
import com.example.exam_system.features.course.entity.CourseSyllabus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CourseMapping {

    @Mapping(target = "instructor", ignore = true)
    Course toCourse(CreateCourseRequest request);

    @Mapping(target = "instructor", ignore = true)
    void updateCourse(@MappingTarget Course course, UpdateCourseRequest request);
}


