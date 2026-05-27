package com.firstclub.membership.repository;

import com.firstclub.membership.entity.UserOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository
public interface UserOrderRepository extends JpaRepository<UserOrder, Long> {

    long countByUserId(Long userId);

    @Query("SELECT COALESCE(SUM(o.amount), 0) FROM UserOrder o " +
           "WHERE o.user.id = :userId AND o.orderDate >= :startDate AND o.orderDate <= :endDate")
    BigDecimal sumAmountByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
