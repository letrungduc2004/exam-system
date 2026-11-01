package com.example.exam_system.features.flashcard.mapper;

import com.example.exam_system.features.flashcard.dto.request.CreateCardSetRequest;
import com.example.exam_system.features.flashcard.entity.CardSet;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CardSetMapping {
    @Mapping(target = "user", ignore = true)
    CardSet toCardSet(CreateCardSetRequest request);
}
