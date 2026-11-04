package com.example.exam_system.features.learning.mapper;

import com.example.exam_system.features.learning.dto.request.KanjiRequest;
import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.entity.Kanji;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {CompoundWordMapper.class})
public interface KanjiMapper {

    @Mapping(target = "publicKanjiId", source = "publicId")
    @Mapping(target = "wordResponse", source = "words")
    KanjiResponse toKanjiResponse(Kanji kanji);

    // words được xử lý trong service để gán rootKanji
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "words", ignore = true)
    Kanji toKanji(KanjiRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "words", ignore = true)
    void toUpdateKanji(@MappingTarget Kanji kanji, KanjiRequest request);
}
