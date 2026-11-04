package com.example.exam_system.features.learning.mapper;

import com.example.exam_system.features.learning.dto.request.VocabularyRequest;
import com.example.exam_system.features.learning.dto.response.VocabularyResponse;
import com.example.exam_system.features.learning.entity.Vocabulary;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface VocabularyMapper {
    @Mapping(target = "publicVocabularyId", source = "publicId")
    VocabularyResponse toVocabularyResponse(Vocabulary vocabulary);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    Vocabulary toVocabulary(VocabularyRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    void toUpdateVocabulary(@MappingTarget Vocabulary vocabulary, VocabularyRequest request);
}
