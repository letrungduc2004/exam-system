package com.example.exam_system.features.payment.repository;

import com.example.exam_system.features.payment.entity.Order;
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

}
