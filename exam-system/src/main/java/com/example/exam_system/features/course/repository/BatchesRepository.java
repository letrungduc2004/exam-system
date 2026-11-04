package com.example.exam_system.features.course.repository;

import com.example.exam_system.features.course.dto.response.CourseBatchesResponse;
import com.example.exam_system.features.course.entity.CourseBatches;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BatchesRepository extends JpaRepository<CourseBatches, Long> {

    @Query("select new com.example.exam_system.features.course.dto.response.CourseBatchesResponse(c.publicId, c.title, c.start, c.schedule, c.maxSize, c.currentSize) " +
            "from CourseBatches c " +
            "where c.course.id =:courseId")
    List<CourseBatchesResponse> findBatchesByCourseId(Long courseId);

    Optional<CourseBatches> findByPublicIdAndCourseActiveTrue(UUID publicId);
}
