package com.example.exam_system.features.course.repository;

import com.example.exam_system.features.course.dto.response.SaleResponse;
import com.example.exam_system.features.course.entity.SaleCourses;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SaleCourseRepository extends JpaRepository<SaleCourses, Long> {

    // Sử dụng JPQL lấy ra danh sách khóa học
//    UUID publicId;
//    String coursesTitle; // Khóa học quan tâm
//    String userName; // Tên người đăng kí khóa học
//    String phoneNumber;
//    String timeSale; // Thời gian tư vấn
//    String saleStatus; // trạng thái: chờ tư vấn, đã tư vấn, hủy
    @Query("select s from SaleCourses s " +
            "join fetch s.course sc " +
            "where (:customInfo is null or LOWER(s.userName) LIKE LOWER(CONCAT('%', :customInfo, '%')) " +
            "or LOWER(s.phoneNumber) LIKE LOWER(CONCAT('%', :customInfo, '%')) " +
            "or LOWER(sc.title) LIKE LOWER(CONCAT('%', :customInfo, '%'))) " +
            "and (:status is null or s.saleStatus =:status)")
    Page<SaleCourses>  getSaleInformation(String customInfo, String status,
                                          Pageable pageable);

    // Lấy chi tiết thông tin sale kèm khóa học
    @Query("select s from SaleCourses s join fetch s.course where s.publicId = :publicId")
    Optional<SaleCourses> findDetailByPublicId(UUID publicId);

    Optional<SaleCourses> findByPublicId(UUID publicId);
}
