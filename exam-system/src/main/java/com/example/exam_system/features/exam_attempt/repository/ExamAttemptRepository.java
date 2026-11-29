package com.example.exam_system.features.exam_attempt.repository;

import com.example.exam_system.features.exam_attempt.entity.ExamAttempt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {
    Optional<ExamAttempt> findByPublicId(UUID publicExamId);

    // Lấy toàn bộ danh sách bài kiểm tra mà người dùng đã làm
    @Query("select a from ExamAttempt a " +
            "where a.user.id =:userId and a.status ='SUBMITTED' ")
    Page<ExamAttempt> findByUserId(UUID userId,  Pageable pageable);

    // ===== ADMIN: Dashboard (feature homepage) =====
    // Số bài đã nộp trong khoảng [fromDate, toDate)
    @Query("select count(a) from ExamAttempt a " +
            "where a.status = 'SUBMITTED' " +
            "and a.submitTime >= :fromDate and a.submitTime < :toDate ")
    long countSubmitted(@Param("fromDate") LocalDateTime fromDate,
                        @Param("toDate") LocalDateTime toDate);

    // Số bài đã nộp và đạt
    @Query("select count(a) from ExamAttempt a " +
            "where a.status = 'SUBMITTED' and a.isPassed = true " +
            "and a.submitTime >= :fromDate and a.submitTime < :toDate ")
    long countPassed(@Param("fromDate") LocalDateTime fromDate,
                     @Param("toDate") LocalDateTime toDate);

    // Số học viên khác nhau có bắt đầu làm bài trong khoảng thời gian
    @Query("select count(distinct a.user.id) from ExamAttempt a " +
            "where a.startTime >= :fromDate and a.startTime < :toDate ")
    long countActiveLearners(@Param("fromDate") LocalDateTime fromDate,
                             @Param("toDate") LocalDateTime toDate);

    // Bài nộp gần nhất
    @Query("select a from ExamAttempt a " +
            "join fetch a.user u " +
            "join fetch a.exam e " +
            "where a.status = 'SUBMITTED' and a.submitTime is not null " +
            "order by a.submitTime desc ")
    List<ExamAttempt> findLatestSubmitted(Pageable pageable);
}
