package com.example.exam_system.features.course.mapper;

import com.example.exam_system.features.course.dto.request.CreateCourseBatches;
import com.example.exam_system.features.course.dto.request.CreateCourseBatchesRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseBatchesRequest;
import com.example.exam_system.features.course.entity.CourseBatches;
import com.example.exam_system.features.course.entity.CourseSyllabus;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface BatchesMapping {

    CourseBatches toCourseBatches(CreateCourseBatches batches);

    CourseBatches toCourseBatches(CreateCourseBatchesRequest request);

    void updateCourseBatches(@MappingTarget CourseBatches batches, UpdateCourseBatchesRequest request);
}
