package com.example.exam_system.features.exam.repository;

import com.example.exam_system.features.exam.entity.QuestionComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionCommentRepository extends JpaRepository<QuestionComment, Long> {

    @Query("select q from QuestionComment q " +
            "join fetch q.user us " +
            "where q.question.id =:questionId")
    List<QuestionComment> getCommentByQuestionId(Long questionId);
}
