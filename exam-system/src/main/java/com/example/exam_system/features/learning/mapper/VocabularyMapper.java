package com.example.exam_system.features.learning.mapper;

import com.example.exam_system.features.learning.dto.response.VocabularyResponse;
import com.example.exam_system.features.learning.entity.Vocabulary;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VocabularyMapper {
    VocabularyResponse toVocabularyResponse(Vocabulary vocabulary);
}
