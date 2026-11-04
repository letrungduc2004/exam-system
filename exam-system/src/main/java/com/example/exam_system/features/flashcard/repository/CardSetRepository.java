package com.example.exam_system.features.flashcard.repository;

import com.example.exam_system.features.flashcard.dto.response.CardSetInfoResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetResponse;
import com.example.exam_system.features.flashcard.entity.CardSet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CardSetRepository extends JpaRepository<CardSet, Long> {

    Optional<CardSet> findByPublicId(UUID publicId);

    @Query("""
                select new com.example.exam_system.features.flashcard.dto.response.CardSetResponse(
                    c.publicId,
                    c.name,
                    c.level,
                    c.type,
                    c.description
                )
                from CardSet c
                where (
                    (:type is null and (c.user.id = :userId or c.type = 'he_thong'))
                    or
                    (:type = 'ca_nhan' and c.user.id = :userId)
                    or
                    (:type = 'he_thong' and c.type = 'he_thong')
                )
            """)
    List<CardSetResponse> getCardSet(
            @Param("userId") UUID userId,
            @Param("type") String type
    );



    @Query("select new com.example.exam_system.features.flashcard.dto.response.CardSetResponse " +
            "(c.publicId, c.name, c.level, c.type, c.description) from CardSet c " +
            "where c.type = 'he_thong'")
    List<CardSetResponse> getCardSetNotToken();


    // Lấy thông tin CardSet hệ thống kèm số thẻ bên trong
    @Query(value = "select new com.example.exam_system.features.flashcard.dto.response.CardSetInfoResponse " +
            "(c.publicId, c.name, c.level, c.type, c.description, " +
            "(select count(i) from CardItem i where i.cardSet.id = c.id)) from CardSet c " +
            "where c.type = 'he_thong'",
            countQuery = "select count(c) from CardSet c where c.type = 'he_thong'")
    Page<CardSetInfoResponse> getCardSetInfo(Pageable pageable);


    // Lấy CardSet theo publicId và type (dùng để chỉ lấy bộ thẻ hệ thống)
    Optional<CardSet> findByPublicIdAndType(UUID publicId, String type);


    // Kiểm tra nếu người dùng cố tình làm không phải do mình tạo hay hệ thống thì báo lỗi
    @Query("select count(c) from CardSet c " +
            "where c.id =:cardSetId and c.user.id !=:userId")
    Long countCardSet(UUID userId, Long cardSetId);


}
