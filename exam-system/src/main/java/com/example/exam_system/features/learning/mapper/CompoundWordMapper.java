package com.example.exam_system.features.learning.mapper;

import com.example.exam_system.features.learning.dto.request.CompoundWordRequest;
import com.example.exam_system.features.learning.dto.response.CompoundWordResponse;
import com.example.exam_system.features.learning.entity.CompoundWord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompoundWordMapper {
    CompoundWordResponse toCompoundWordResponse(CompoundWord compoundWord);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "rootKanji", ignore = true)
    CompoundWord toCompoundWord(CompoundWordRequest request);
}
