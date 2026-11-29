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

    // ===== ADMIN: Dashboard (feature homepage) =====
    // Tổng doanh thu của đơn PAID trong khoảng [fromDate, toDate)
    @Query("select coalesce(sum(o.unitPrice), 0) from Order o " +
            "where o.status = 'PAID' " +
            "and o.paidAt >= :fromDate and o.paidAt < :toDate ")
    Long sumPaidRevenue(@Param("fromDate") LocalDateTime fromDate,
                        @Param("toDate") LocalDateTime toDate);

    // Thời điểm thanh toán + số tiền của đơn PAID để vẽ biểu đồ: phần tử [0] = paidAt, [1] = unitPrice
    @Query("select o.paidAt, o.unitPrice from Order o " +
            "where o.status = 'PAID' " +
            "and o.paidAt >= :fromDate and o.paidAt < :toDate ")
    List<Object[]> findPaidAmountsBetween(@Param("fromDate") LocalDateTime fromDate,
                                          @Param("toDate") LocalDateTime toDate);

    // Các đơn PAID mới nhất
    @Query("select o from Order o " +
            "join fetch o.exam e " +
            "join fetch o.user u " +
            "where o.status = 'PAID' " +
            "order by o.paidAt desc, o.id desc ")
    List<Order> findLatestPaidOrders(Pageable pageable);
}
