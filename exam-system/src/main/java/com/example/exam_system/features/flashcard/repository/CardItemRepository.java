package com.example.exam_system.features.flashcard.repository;

import com.example.exam_system.features.flashcard.dto.response.CardItemResponse;
import com.example.exam_system.features.flashcard.entity.CardItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface CardItemRepository extends JpaRepository<CardItem, Long> {
    @Query("select new com.example.exam_system.features.flashcard.dto.response.CardItemResponse" +
            "(c.publicId, c.word, c.sinoVietnamese, c.meaning, c.type) from CardItem c " +
            "where c.cardSet.id =:cardSetId")
    List<CardItemResponse> getCardItem(Long cardSetId);
}
