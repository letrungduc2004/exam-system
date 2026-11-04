package com.example.exam_system.features.exam.repository;

import com.example.exam_system.features.exam.dto.response.AdminExplanationResponse;
import com.example.exam_system.features.exam.entity.Explanation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExplanationRepository extends JpaRepository<Explanation, Long> {
    @Query("select qe from Explanation qe where qe.question.id in :questionIds")
    List<Explanation> findByQuestionIdIn(@Param("questionIds") List<Long> questionIds);

    // ADMIN: Lấy lời giải thích theo danh sách questionId
    @Query("select new com.example.exam_system.features.exam.dto.response.AdminExplanationResponse(qe.id, qe.explanation, qe.question.id) " +
            "from Explanation qe " +
            "where qe.question.id in :questionIds")
    List<AdminExplanationResponse> getExplanationForAdmin(@Param("questionIds") List<Long> questionIds);

    // ADMIN: Load toàn bộ lời giải thích của bài thi để cập nhật
    @Query("select qe from Explanation qe where qe.question.examPart.exam.id = :examId")
    List<Explanation> findAllByExamId(@Param("examId") Long examId);

    // ADMIN: Xóa lời giải thích của các câu hỏi bị xóa
    @Modifying(flushAutomatically = true)
    @Query("delete from Explanation qe where qe.question.id in :questionIds")
    int deleteByQuestionIds(@Param("questionIds") List<Long> questionIds);
}
