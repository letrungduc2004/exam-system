package com.example.exam_system.features.course.repository;

import com.example.exam_system.features.course.dto.response.CommentResponse;
import com.example.exam_system.features.course.entity.CourseComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseCommentRepository extends JpaRepository<CourseComment, Long> {

    @Query("select new com.example.exam_system.features.course.dto.response.CommentResponse(c.userName, c.comment, c.ratingCount) " +
            "from CourseComment c " +
            "where c.course.id =:courseId ")
    List<CommentResponse> findCommentByCourseId(Long courseId);
}
