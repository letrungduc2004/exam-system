package com.example.exam_system.features.course.mapper;

import com.example.exam_system.features.course.dto.request.CreateSaleCourseRequest;
import com.example.exam_system.features.course.dto.response.SaleResponse;
import com.example.exam_system.features.course.entity.SaleCourses;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SaleCourseMapping {

    @Mapping(target = "course" , ignore = true)
    SaleCourses toSaleCourses(CreateSaleCourseRequest request);

    @Mapping(target = "coursesTitle" , source = "course.title")
    SaleResponse toSaleResponse(SaleCourses courses);
    List<SaleResponse> toSaleResponse(List<SaleCourses> courses);
}
