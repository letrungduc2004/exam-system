package com.example.exam_system.features.account.repository;

import com.example.exam_system.config.security.ApplicationInitConfig;
import com.example.exam_system.features.account.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    @Query("select distinct u from User u " +
            "left join fetch u.roles " +
            "where u.email = :email and u.status = true ")
    Optional<User> findByIdAndStatus(@Param("email") String email);

    // Dùng cho JWT validator: rỗng nếu không có user mang email này, false nếu tài khoản bị khóa
    @Query("select u.status from User u where u.email = :email ")
    boolean findStatusByEmail(@Param("email") String email);

    @Query("select u from User u where " +
            "(:name IS NULL or LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%'))  " +
            "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :name, '%'))) " +
            "and (:status is null or u.status =:status) " +
            "and u.email != '" + ApplicationInitConfig.ADMIN_EMAIL + "' " )
    Page<User> getAccountInfo(String name, Boolean status, Pageable pageable);

    // ===== ADMIN: Dashboard (feature homepage) =====
    // createdAt chỉ lưu ngày (TemporalType.DATE) nên lọc theo khoảng ngày [fromDate, toDate)
    @Query("select count(u) from User u " +
            "where u.email != '" + ApplicationInitConfig.ADMIN_EMAIL + "' " +
            "and u.createdAt >= :fromDate and u.createdAt < :toDate ")
    long countNewUsers(@Param("fromDate") Date fromDate,
                       @Param("toDate") Date toDate);

    // Ngày tạo của từng tài khoản mới để vẽ biểu đồ
    @Query("select u.createdAt from User u " +
            "where u.email != '" + ApplicationInitConfig.ADMIN_EMAIL + "' " +
            "and u.createdAt >= :fromDate and u.createdAt < :toDate ")
    List<Date> findNewUserDatesBetween(@Param("fromDate") Date fromDate,
                                       @Param("toDate") Date toDate);

    // Tài khoản đăng ký gần nhất
    @Query("select u from User u " +
            "where u.email != '" + ApplicationInitConfig.ADMIN_EMAIL + "' and u.createdAt is not null " +
            "order by u.createdAt desc ")
    List<User> findLatestUsers(Pageable pageable);

    // Lấy tài khoản Admin
    @Query("select u from User u " +
            "where u.email = '" + ApplicationInitConfig.ADMIN_EMAIL + "'")
    Optional<User> getAdminAccount();
}
