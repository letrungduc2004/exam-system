package com.example.exam_system.features.learning.mapper;

import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.entity.Grammar;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GrammarMapper {
    GrammarResponse toGrammarResponse(Grammar grammar);
}
