package com.example.exam_system.features.payment.repository;

import com.example.exam_system.features.payment.entity.Order;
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
public interface OrderRepository extends JpaRepository<Order, Long> {
    boolean existsByOrderCode(String orderCode);

    Optional<Order> findByOrderCode(String orderCode);

    @Query("select o from Order o " +
            "join fetch o.exam e " +
            "where o.user.id = :userId " +
            "and (:title is null or e.title like %:title%) ")
    Page<Order> getInformationOrder(@Param("userId") UUID userId,
                                    @Param("title") String title,
                                    Pageable pageable);

    // ADMIN: lấy toàn bộ giao dịch
    // Lọc theo thời gian thanh toán paidAt trong khoảng [fromDate, toDate)
    @Query(value = "select o from Order o " +
            "join fetch o.exam e " +
            "join fetch o.user u " +
            "where (:title is null or e.title like %:title%) " +
            "and (:status is null or o.status = :status) " +
            "and (:fromDate is null or o.paidAt >= :fromDate) " +
            "and (:toDate is null or o.paidAt < :toDate) ",
            countQuery = "select count(o) from Order o " +
                    "join o.exam e " +
                    "where (:title is null or e.title like %:title%) " +
                    "and (:status is null or o.status = :status) " +
                    "and (:fromDate is null or o.paidAt >= :fromDate) " +
                    "and (:toDate is null or o.paidAt < :toDate) ")
    Page<Order> getAllTransaction(@Param("title") String title,
                                  @Param("status") String status,
                                  @Param("fromDate") LocalDateTime fromDate,
                                  @Param("toDate") LocalDateTime toDate,
                                  Pageable pageable);

}
