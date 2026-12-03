package com.example.exam_system.features.flashcard.mapper;

import com.example.exam_system.features.flashcard.dto.request.CreateCardSetRequest;
import com.example.exam_system.features.flashcard.dto.request.UpdateCardSetRequest;
import com.example.exam_system.features.flashcard.entity.CardSet;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CardSetMapping {
    @Mapping(target = "user", ignore = true)
    CardSet toCardSet(CreateCardSetRequest request);

    // Cập nhật name, level, description của bộ thẻ, field null thì giữ nguyên
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(target = "kind", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateCardSet(@MappingTarget CardSet cardSet, UpdateCardSetRequest request);
}
