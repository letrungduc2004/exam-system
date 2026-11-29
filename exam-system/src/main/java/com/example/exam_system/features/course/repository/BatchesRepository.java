package com.example.exam_system.features.course.repository;

import com.example.exam_system.features.course.dto.response.CourseBatchesResponse;
import com.example.exam_system.features.course.entity.CourseBatches;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BatchesRepository extends JpaRepository<CourseBatches, Long> {

    @Query("select new com.example.exam_system.features.course.dto.response.CourseBatchesResponse(c.publicId, c.title, c.start, c.schedule, c.maxSize, c.currentSize) " +
            "from CourseBatches c " +
            "where c.course.id =:courseId " +
            "order by c.start asc, c.id asc")
    List<CourseBatchesResponse> findBatchesByCourseId(Long courseId);

    Optional<CourseBatches> findByPublicIdAndCourseActiveTrue(UUID publicId);

    // ===== ADMIN: Dashboard (feature homepage) =====
    // Lớp đang mở: khóa học chưa bị xóa mềm và lớp còn chỗ
    @Query("select b from CourseBatches b " +
            "join fetch b.course c " +
            "left join fetch c.instructor i " +
            "where c.active = true " +
            "and coalesce(b.currentSize, 0) < b.maxSize " +
            "order by b.start asc, b.id asc")
    List<CourseBatches> findOpenBatches(Pageable pageable);

    @Query("select count(b) from CourseBatches b " +
            "where b.course.active = true " +
            "and coalesce(b.currentSize, 0) < b.maxSize")
    long countOpenBatches();
}
