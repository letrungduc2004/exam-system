package com.example.exam_system.features.flashcard.repository;

import com.example.exam_system.features.flashcard.entity.CardQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CardQuestionRepository extends JpaRepository<CardQuestion, Long> {

    boolean existsByCardSet_IdAndQuestion_Id(Long cardSetId, Long questionId);

    Optional<CardQuestion> findByCardSet_IdAndQuestion_Id(Long cardSetId, Long questionId);

    // Id các câu hỏi đã có trong bộ thẻ (dùng khi lưu hàng loạt để bỏ qua câu trùng)
    @Query("select q.question.id from CardQuestion q where q.cardSet.id = :cardSetId")
    List<Long> findQuestionIdsByCardSetId(@Param("cardSetId") Long cardSetId);

    // publicId các bộ thẻ của người dùng đã chứa câu hỏi
    @Query("select q.cardSet.publicId from CardQuestion q " +
            "where q.cardSet.user.id = :userId and q.question.id = :questionId")
    List<UUID> findCardSetPublicIdsContainingQuestion(@Param("userId") UUID userId,
                                                      @Param("questionId") Long questionId);

    // Thẻ câu hỏi của bộ thẻ kèm câu hỏi, phần thi, bài thi (màn ôn tập), cũ trước mới sau
    @Query("select q from CardQuestion q " +
            "join fetch q.question ques " +
            "join fetch ques.examPart part " +
            "join fetch part.exam " +
            "where q.cardSet.id = :cardSetId " +
            "order by q.id asc")
    List<CardQuestion> findReviewByCardSetId(@Param("cardSetId") Long cardSetId);

    // Thẻ câu hỏi theo publicId kèm bộ thẻ và chủ bộ thẻ (dùng khi chấm đáp án)
    @Query("select q from CardQuestion q " +
            "join fetch q.cardSet s " +
            "left join fetch s.user " +
            "join fetch q.question " +
            "where q.publicId = :publicId")
    Optional<CardQuestion> findWithCardSetByPublicId(@Param("publicId") UUID publicId);

    // Xóa toàn bộ thẻ câu hỏi thuộc bộ thẻ
    @Modifying
    @Query("delete from CardQuestion q where q.cardSet.id = :cardSetId")
    void deleteByCardSetId(@Param("cardSetId") Long cardSetId);
}
