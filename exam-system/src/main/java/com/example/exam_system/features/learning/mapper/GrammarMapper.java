package com.example.exam_system.features.learning.mapper;

import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.entity.Grammar;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GrammarMapper {
    @Mapping(target = "publicGrammarId", source = "publicId")
    GrammarResponse toGrammarResponse(Grammar grammar);
}
