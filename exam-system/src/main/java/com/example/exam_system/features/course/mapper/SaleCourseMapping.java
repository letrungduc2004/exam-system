package com.example.exam_system.features.course.mapper;

import com.example.exam_system.features.course.dto.request.CreateSaleCourseRequest;
import com.example.exam_system.features.course.entity.SaleCourses;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SaleCourseMapping {

    @Mapping(target = "course" , ignore = true)
    SaleCourses toSaleCourses(CreateSaleCourseRequest request);


}
