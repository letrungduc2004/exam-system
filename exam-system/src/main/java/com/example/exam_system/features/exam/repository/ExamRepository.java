package com.example.exam_system.features.exam.repository;

import com.example.exam_system.features.exam.dto.response.AdminExamDetailResponse;
import com.example.exam_system.features.exam.dto.response.AdminExamResponse;
import com.example.exam_system.features.exam.dto.response.ExamFieldResponse;
import com.example.exam_system.features.exam.dto.response.ExamHistoryResponse;
import com.example.exam_system.features.exam.entity.Exam;
import com.example.exam_system.features.exam.repository.projection.ExamDetailProjection;
import com.example.exam_system.features.exam.repository.projection.ExamProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {

    // AND o.status = 'PAID' AND o.isActive = true: kiểm tra 2 case
    // 1. trạng thái đã thanh toán và bài thi không bị cấm(vi phạm chính sách)
    // 2. nếu bài thi bị cấm mà không thêm (o.isActive = true) =>  2 bài thi giống nhau xhien
    @Query("select e.publicId as publicExamId, e.title as title, e.examType as examType, e.duration as duration, " +
            "e.level as level, e.difficulty as difficulty, e.price as price, e.discription as discription, " +
            "e.start as start, e.userCount as userCount  " +
            ", (CASE WHEN EXISTS (SELECT 1 FROM Order o WHERE o.exam = e AND o.user.id = :userId AND o.status = 'PAID' AND o.isActive = true) THEN true ELSE false END) as isActive " +
            "from Exam e " +
            //"left join Order o on o.exam = e AND o.user.id = :userId AND o.status = 'PAID' AND o.isActive = true " +
            "where (:examType is null or e.examType in :examType) " +
            "and (:difficulty is null or e.difficulty in :difficulty ) " +
            "and (:level is null or e.level in :level ) " +
            "and (:priceFrom is null or e.price >=:priceFrom ) " +
            "and (:priceTo is null or e.price <=:priceTo )")
    Page<ExamProjection> getExam(@Param("userId") UUID userId, @Param("examType") List<String> examType,
                                 @Param("difficulty") List<Integer> difficulty, @Param("level") List<String> level,
                                 @Param("priceFrom") Double priceFrom, @Param("priceTo") Double priceTo, Pageable pageable);


    @Query("select e.publicId as publicExamId, e.title as title, e.examType as examType, e.duration as duration, " +
            "e.level as level, e.difficulty as difficulty, e.price as price, e.discription as discription, " +
            "e.start as start, e.userCount as userCount  from Exam e " +
            "where (:examType is null or e.examType in :examType) " +
            "and (:difficulty is null or e.difficulty in :difficulty ) " +
            "and (:level is null or e.level in :level ) " +
            "and (:priceFrom is null or e.price >=:priceFrom ) " +
            "and (:priceTo is null or e.price <=:priceTo )")
    Page<ExamProjection> getExamNoToken(@Param("examType") List<String> examType,
                                        @Param("difficulty") List<Integer> difficulty, @Param("level") List<String> level,
                                        @Param("priceFrom") Double priceFrom, @Param("priceTo") Double priceTo, Pageable pageable);

    @Query("select new com.example.exam_system.features.exam.dto.response.ExamFieldResponse(e.publicId, e.title, e.examType, e.duration, e.level) "
            +
            "from Exam e " +
            "where e.publicId =:publicId")
    Optional<ExamFieldResponse> getExamForAttempt(@Param("publicId") UUID publicId);


    @Query("select new com.example.exam_system.features.exam.dto.response.ExamHistoryResponse(e.publicId, e.title, e.examType, e.level) "
            +
            "from Exam e " +
            "where e.publicId =:publicId")
    Optional<ExamHistoryResponse> getExamForHistory(@Param("publicId") UUID publicId);

    Optional<Exam> findByPublicId(UUID publicExamId);

    @Query("select e from Exam e where e.publicId in :publicExamId " +
            "order by e.id asc ")
    List<Exam> findByListPublicId(List<UUID> publicExamId);

    boolean existsByTitle(String title);

    // ADMIN: Cập nhật bài thi -> kiểm tra trùng tên với bài thi khác
    boolean existsByTitleAndIdNot(String title, Long id);

    // ADMIN: Bài thi đã có lượt làm -> không cho xóa phần thi, câu hỏi
    @Query("select case when count(a) > 0 then true else false end " +
            "from ExamAttempt a where a.exam.id = :examId")
    boolean existsAttemptByExamId(@Param("examId") Long examId);

    // Mục đích của câu Query: không phải là lấy thông tin chi tiết của Order,
    // mà trả lời câu hỏi dạng True/False: "User này đã có bất kỳ một order nào hợp lệ cho bài thi này chưa?".
    // Vậy nên sử dụng
    // left join Order o on o.exam = e AND o.user.id = :userId AND o.status = 'PAID' AND o.isActive = true
    // vẫn chưa chặt vì nếu hiển thị 2 bài thi thanh toán giống nhau thì vẫn hiển thị 2 lần khi getExam
    @Query("select e.publicId as publicExamId, e.title as title, e.examType as examType, " +
            "e.duration as duration, e.level as level, e.difficulty as difficulty, e.price as price, " +
            "e.discription as discription, e.start as start, e.userCount as userCount, " +
            "e.totalQuestion as totalQuestion, e.maxScore as maxScore, " +
            "(CASE WHEN EXISTS (SELECT 1 FROM Order o WHERE o.exam = e AND o.user.id = :userId AND o.status = 'PAID' AND o.isActive = true) THEN true ELSE false END) as isActive from Exam e " +
            "where e.publicId = :publicExamId")
    Optional<ExamDetailProjection> findByExamDetail(@Param("userId") UUID userId, @Param("publicExamId") UUID publicExamId);

    // QUERY 3: Lấy random 3 bài thi liên quan trên hệ thống
    @Query("SELECT e.publicId as publicExamId, e.title as title, e.examType as examType, e.duration as duration, " +
            "e.level as level, e.difficulty as difficulty, e.price as price, e.discription as discription, " +
            "e.start as start, e.userCount as userCount, " +
            "(CASE WHEN EXISTS (SELECT 1 FROM Order o WHERE o.exam = e AND o.user.id = :userId AND o.status = 'PAID' AND o.isActive = true) THEN true ELSE false END) as isActive FROM Exam e " +
            "WHERE e.publicId <> :publicExamId ORDER BY function('RAND')")
    List<ExamProjection> getRandomRelatedExams(@Param("userId") UUID userId, @Param("publicExamId") UUID publicExamId, Pageable pageable);

// ADMIN
    // Danh sách bài thi: đếm số phần thi, số câu hỏi bằng subquery để không bị nhân dòng khi phân trang
    @Query(value = "select new com.example.exam_system.features.exam.dto.response.AdminExamResponse(" +
            "e.publicId, e.title, e.examType, e.level, e.duration, e.maxScore, " +
            "(select count(ep.id) from ExamPart ep where ep.exam = e), " +
            "(select count(q.id) from Question q where q.examPart.exam = e)) " +
            "from Exam e",
            countQuery = "select count(e) from Exam e")
    Page<AdminExamResponse> getExamForAdmin(Pageable pageable);

    // Thông tin chung của bài thi (màn hình cập nhật)
    @Query("select new com.example.exam_system.features.exam.dto.response.AdminExamDetailResponse(" +
            "e.publicId, e.title, e.examType, e.level, e.difficulty, e.price, e.discription) " +
            "from Exam e " +
            "where e.publicId = :publicExamId")
    Optional<AdminExamDetailResponse> getExamDetailForAdmin(@Param("publicExamId") UUID publicExamId);
}
