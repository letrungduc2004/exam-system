package com.example.exam_system.features.flashcard.mapper;

import com.example.exam_system.features.flashcard.dto.request.CreateCardItemRequest;
import com.example.exam_system.features.flashcard.entity.CardItem;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CardItemMapping {

    CardItem toCardItem(CreateCardItemRequest request);

    List<CardItem> toCardListItem(List<CreateCardItemRequest> request);
}
