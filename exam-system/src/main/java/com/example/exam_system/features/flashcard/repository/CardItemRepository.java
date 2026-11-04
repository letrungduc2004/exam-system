package com.example.exam_system.features.flashcard.repository;

import com.example.exam_system.features.flashcard.dto.response.CardItemDetailResponse;
import com.example.exam_system.features.flashcard.dto.response.CardItemResponse;
import com.example.exam_system.features.flashcard.entity.CardItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface CardItemRepository extends JpaRepository<CardItem, Long> {
    @Query("select new com.example.exam_system.features.flashcard.dto.response.CardItemResponse" +
            "(c.publicId, c.word, c.hiragana, c.meaning, c.type) from CardItem c " +
            "where c.cardSet.id =:cardSetId")
    List<CardItemResponse> getCardItem(Long cardSetId);

    @Query("select new com.example.exam_system.features.flashcard.dto.response.CardItemDetailResponse" +
            "(c.publicId, c.word, c.hiragana, c.meaning, c.type) from CardItem c " +
            "where c.cardSet.id =:cardSetId")
    List<CardItemDetailResponse> getCardItemDetail(Long cardSetId);

    Optional<CardItem> findByPublicId(UUID publicId);

    // Lấy CardItem theo publicId và phải thuộc đúng bộ thẻ
    Optional<CardItem> findByPublicIdAndCardSet_Id(UUID publicId, Long cardSetId);

    // Xóa toàn bộ thẻ thuộc bộ thẻ
    @Modifying
    @Query("delete from CardItem c where c.cardSet.id =:cardSetId")
    void deleteByCardSetId(Long cardSetId);
}
