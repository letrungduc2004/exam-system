package com.example.exam_system.features.flashcard.mapper;

import com.example.exam_system.features.flashcard.dto.request.CreateCardTestRequest;
import com.example.exam_system.features.flashcard.entity.CardTest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CardTestMapping {
//    @Mapping(target = "user", ignore = true)
//    @Mapping(target = "flashCard", ignore = true)
//    CardTest toCardTest(CreateCardTestRequest request);
}

