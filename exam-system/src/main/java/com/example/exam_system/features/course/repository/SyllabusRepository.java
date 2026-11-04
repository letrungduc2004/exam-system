package com.example.exam_system.features.course.repository;

import com.example.exam_system.features.course.dto.response.SyllabusResponse;
import com.example.exam_system.features.course.entity.CourseSyllabus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SyllabusRepository extends JpaRepository<CourseSyllabus, Long> {


    @Query("select new com.example.exam_system.features.course.dto.response.SyllabusResponse(c.publicId, c.stageLabel, c.title,c.content ) " +
            "from CourseSyllabus c " +
            "where c.course.id =:courseId")
    List<SyllabusResponse> findSyllabusByCourseId(Long courseId);

    Optional<CourseSyllabus> findByPublicIdAndCourseActiveTrue(UUID publicId);
}
