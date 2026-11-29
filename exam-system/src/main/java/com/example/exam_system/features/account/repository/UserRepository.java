package com.example.exam_system.features.account.repository;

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
    boolean existsByUserName(String userName);

    Optional<User> findByUserName(String userName);

    Optional<User> findByEmail(String email);

    // Dùng cho JWT validator: token của tài khoản đã bị khóa sẽ bị từ chối
    boolean existsByUserNameAndStatusFalse(String userName);

    @Query("select u from User u where " +
            "(:name IS NULL or LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%'))  " +
            "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :name, '%'))) " +
            "and (:status is null or u.status =:status) " +
            "and u.userName != 'Admin' " )
    Page<User> getAccountInfo(String name, Boolean status, Pageable pageable);

    // ===== ADMIN: Dashboard (feature homepage) =====
    // createdAt chỉ lưu ngày (TemporalType.DATE) nên lọc theo khoảng ngày [fromDate, toDate)
    @Query("select count(u) from User u " +
            "where u.userName != 'Admin' " +
            "and u.createdAt >= :fromDate and u.createdAt < :toDate ")
    long countNewUsers(@Param("fromDate") Date fromDate,
                       @Param("toDate") Date toDate);

    // Ngày tạo của từng tài khoản mới để vẽ biểu đồ
    @Query("select u.createdAt from User u " +
            "where u.userName != 'Admin' " +
            "and u.createdAt >= :fromDate and u.createdAt < :toDate ")
    List<Date> findNewUserDatesBetween(@Param("fromDate") Date fromDate,
                                       @Param("toDate") Date toDate);

    // Tài khoản đăng ký gần nhất
    @Query("select u from User u " +
            "where u.userName != 'Admin' and u.createdAt is not null " +
            "order by u.createdAt desc ")
    List<User> findLatestUsers(Pageable pageable);
}
