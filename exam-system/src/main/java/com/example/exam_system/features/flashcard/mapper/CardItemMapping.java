package com.example.exam_system.features.flashcard.mapper;

import com.example.exam_system.features.flashcard.dto.request.CardItemRequest;
import com.example.exam_system.features.flashcard.dto.request.CreateCardItemRequest;
import com.example.exam_system.features.flashcard.entity.CardItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CardItemMapping {

    CardItem toCardItem(CreateCardItemRequest request);

    List<CardItem> toCardListItem(List<CreateCardItemRequest> request);

    // Cập nhật thẻ có sẵn, field null thì giữ nguyên
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "cardSet", ignore = true)
    void updateCardItem(@MappingTarget CardItem cardItem, CardItemRequest request);
}
