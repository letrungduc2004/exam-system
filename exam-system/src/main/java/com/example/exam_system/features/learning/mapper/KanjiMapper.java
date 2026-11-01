package com.example.exam_system.features.learning.mapper;

import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.entity.Kanji;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CompoundWordMapper.class})
public interface KanjiMapper {

    @Mapping(target = "publicKanjiId", source = "publicId")
    @Mapping(target = "wordResponse", source = "words")
    KanjiResponse toKanjiResponse(Kanji kanji);
}
