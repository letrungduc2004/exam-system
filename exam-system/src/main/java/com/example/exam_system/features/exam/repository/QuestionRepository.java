package com.example.exam_system.features.exam.repository;

import com.example.exam_system.features.exam.dto.response.AdminQuestionResponse;
import com.example.exam_system.features.exam.dto.response.QuestionFieldResponse;
import com.example.exam_system.features.exam.dto.response.QuestionHistoryResponse;
import com.example.exam_system.features.exam.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
// BJT Logic
    // Lấy các Question dựa vào List ID của các Part
    @Query("select new com.example.exam_system.features.exam.dto.response.QuestionFieldResponse(q.id, q.content, q.examPart.id) "+
            "from Question q " +
            "where q.examPart.id in :partId " +
            "order by q.id asc ")
    List<QuestionFieldResponse> getQuestionByPartId(@Param("partId") List<Long> partId);

// JLPT Logic
    // Lấy các Question dựa vào ID của ExamPart

    // Kiểm tra câu hỏi nằm trong part hiện tại
    @Query("select count(que) from Question que " +
            "where que.id in :questionId " +
            "and que.examPart.id !=:partId")
    Long countQuestionInvalid(Long partId, List<Long> questionId);


//    private Long questionId;
//    private String questionContent;
//    private String explaining;
    @Query("select new com.example.exam_system.features.exam.dto.response.QuestionHistoryResponse(q.id, q.content, ex.explanation ,q.examPart.id) "+
            "from Question q " +
            "join Explanation ex on ex.question.id = q.id " +
            "where q.examPart.id in :partId " +
            "order by q.id asc ")
    List<QuestionHistoryResponse> getQuestionForHistory(@Param("partId") List<Long> partId);

    @Query("select q from Question q " +
            "join fetch q.options ops " +
            "where q.id =:questionId")
    Optional<Question> getQuestionById(Long questionId);

    // ADMIN: Lấy các câu hỏi theo danh sách partId
    @Query("select new com.example.exam_system.features.exam.dto.response.AdminQuestionResponse(q.id, q.content, q.scoreWeight, q.examPart.id) " +
            "from Question q " +
            "where q.examPart.id in :partId " +
            "order by q.id asc ")
    List<AdminQuestionResponse> getQuestionForAdmin(@Param("partId") List<Long> partId);

    // ADMIN: Load toàn bộ câu hỏi của bài thi để cập nhật
    @Query("select q from Question q where q.examPart.exam.id = :examId")
    List<Question> findAllByExamId(@Param("examId") Long examId);

    // ADMIN: Id câu hỏi trong phần thi (để xóa phần thi)
    @Query("select q.id from Question q where q.examPart.id = :partId")
    List<Long> findIdByPartId(@Param("partId") Long partId);

    // ADMIN: Câu hỏi đã có bình luận hoặc báo cáo -> không cho xóa
    @Query("select case when count(c) > 0 then true else false end " +
            "from QuestionComment c where c.question.id in :questionIds")
    boolean existsCommentByQuestionIds(@Param("questionIds") List<Long> questionIds);

    @Query("select case when count(r) > 0 then true else false end " +
            "from QuestionReport r where r.question.id in :questionIds")
    boolean existsReportByQuestionIds(@Param("questionIds") List<Long> questionIds);

    // ADMIN: Xóa câu hỏi (đáp án, lời giải thích phải xóa trước)
    // clearAutomatically: bỏ entity cũ trong persistence context sau khi xóa
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Question q where q.id in :questionIds")
    int deleteByIds(@Param("questionIds") List<Long> questionIds);

    // ADMIN: Nội dung câu hỏi đã tồn tại ở câu hỏi khác (content là unique)
    @Query("select q.content from Question q " +
            "where q.content in :contents " +
            "and q.id not in :questionIds")
    List<String> findDuplicateContent(@Param("contents") List<String> contents,
                                      @Param("questionIds") List<Long> questionIds);
}
