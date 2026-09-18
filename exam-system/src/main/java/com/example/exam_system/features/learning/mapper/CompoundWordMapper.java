package com.example.exam_system.features.learning.mapper;

import com.example.exam_system.features.learning.dto.response.CompoundWordResponse;
import com.example.exam_system.features.learning.entity.CompoundWord;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompoundWordMapper {
    CompoundWordResponse toCompoundWordResponse(CompoundWord compoundWord);
}
