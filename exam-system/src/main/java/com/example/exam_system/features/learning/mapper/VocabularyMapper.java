package com.example.exam_system.features.learning.mapper;

import com.example.exam_system.features.learning.dto.response.VocabularyResponse;
import com.example.exam_system.features.learning.entity.Vocabulary;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VocabularyMapper {
    @Mapping(target = "publicVocabularyId", source = "publicId")
    VocabularyResponse toVocabularyResponse(Vocabulary vocabulary);
}
