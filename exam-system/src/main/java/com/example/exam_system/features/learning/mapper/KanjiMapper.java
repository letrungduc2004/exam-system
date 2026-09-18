package com.example.exam_system.features.learning.mapper;

import com.example.exam_system.features.learning.dto.response.CompoundWordResponse;
import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.entity.CompoundWord;
import com.example.exam_system.features.learning.entity.Kanji;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface KanjiMapper {

    @Mapping(target = "wordResponse", source = "words", qualifiedByName = "mapFirstWord")
    KanjiResponse toKanjiResponse(Kanji kanji);

    @Named("mapFirstWord")
    default CompoundWordResponse mapFirstWord(List<CompoundWord> words) {
        if (words == null || words.isEmpty()) {
            return null;
        }
        CompoundWord word = words.get(0);
        return CompoundWordResponse.builder()
                .kanji(word.getKanji())
                .meaning(word.getMeaning())
                .build();
    }
}
