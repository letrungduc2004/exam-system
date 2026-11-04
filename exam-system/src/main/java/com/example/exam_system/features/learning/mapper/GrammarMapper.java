package com.example.exam_system.features.learning.mapper;

import com.example.exam_system.features.learning.dto.request.GrammarRequest;
import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.entity.Grammar;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GrammarMapper {
    @Mapping(target = "publicGrammarId", source = "publicId")
    GrammarResponse toGrammarResponse(Grammar grammar);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    Grammar toGrammar(GrammarRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    void toUpdateGrammar(@MappingTarget Grammar grammar, GrammarRequest request);
}
