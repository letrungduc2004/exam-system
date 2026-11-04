package com.example.exam_system.features.course.repository;

import com.example.exam_system.features.course.dto.response.CourseDetailResponse;
import com.example.exam_system.features.course.dto.response.CourseFieldResponse;
import com.example.exam_system.features.course.dto.response.CourseResponse;
import com.example.exam_system.features.course.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    // nếu tham số title = null thì delive query sẽ gắn title = null
    // nếu muốn tham số null thì không gán query thì dùng @Query
    @Query("select new com.example.exam_system.features.course.dto.response.CourseResponse(c.publicId, c.title, c.type, c.img, " +
            "c.start, c.schedule, c.timeSlot, c.size, c.price,c.evaluate, c.userCount, ins.fullName) from Course c " +
            "join c.instructor ins " +
            "where (:title is null or c.title like concat('%', :title, '%')) " +
            "and (:type is null or c.type=:type) " +
            "and c.active = true")
    List<CourseResponse> findByTitleAndType(@Param("title") String title,
                                            @Param("type") String type);

    @Query("select new com.example.exam_system.features.course.dto.response.CourseFieldResponse(c.publicId, c.title, c.type, " +
            " c.price,c.evaluate, c.userCount, ins.fullName, ins.skill) from Course c " +
            "join c.instructor ins " +
            "where (:type is null or c.type =:type ) " +
            "and c.active = true")
    List<CourseFieldResponse> getFieldCourse(@Param("type") String type);

    @Query("select new  com.example.exam_system.features.course.dto.response.CourseDetailResponse(c.id, c.publicId, c.title, c.type, c.img, " +
            "c.schedule, c.timeSlot, c.size, c.price, c.start ,c.instructor.id ) from Course c " +
            "where c.publicId =:publicCourseId " +
            "and c.active = true")
    Optional<CourseDetailResponse> findCourseDetail(UUID publicCourseId);

    Optional<Course> findByPublicIdAndActiveTrue(UUID publicId);

    // Tính cả khóa đã xóa mềm vì cột title là unique trên DB
    boolean existsByTitleAndPublicIdNot(String title, UUID publicId);
}
