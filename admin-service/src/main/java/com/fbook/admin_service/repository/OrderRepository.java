package com.fbook.admin_service.repository;

import com.fbook.admin_service.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    /**
     * Lấy order kèm theo items và book details
     */
    @Query("SELECT o FROM Order o " +
            "LEFT JOIN FETCH o.user " +
            "LEFT JOIN FETCH o.orderItems oi " +
            "LEFT JOIN FETCH oi.book " +
            "WHERE o.orderId = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    @Query("SELECT o FROM Order o WHERE o.status != 'CART' ORDER BY o.orderDate DESC")
    Page<Order> findRecentOrders(Pageable pageable);

    // Tổng doanh thu theo khoảng thời gian (không tính CART và PENDING)
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o " +
            "WHERE o.orderDate BETWEEN :startDate AND :endDate " +
            "AND o.status IN ('PAID', 'COMPLETED', 'SHIPPING', 'DELIVERED', 'CONFIRMED', 'PROCESSING')")
    Double calculateRevenueBetweenDates(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Doanh thu theo từng tháng (12 tháng gần nhất)
    @Query(value =
            "SELECT DATE_FORMAT(order_date, '%Y-%m') as month, " +
                    "COALESCE(SUM(total_amount), 0) as revenue " +
                    "FROM orders " +
                    "WHERE order_date >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
                    "AND status IN ('PAID', 'COMPLETED', 'SHIPPING', 'DELIVERED', 'CONFIRMED', 'PROCESSING') " +
                    "GROUP BY DATE_FORMAT(order_date, '%Y-%m') " +
                    "ORDER BY month",
            nativeQuery = true)
    List<Object[]> getMonthlyRevenueLast12Months();

    // Đếm đơn hàng theo trạng thái (không tính CART)
    @Query("SELECT o.status, COUNT(o) FROM Order o " +
            "WHERE o.status != 'CART' " +
            "GROUP BY o.status")
    List<Object[]> countOrdersByStatus();

    // Đếm tổng đơn hàng (không tính CART)
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status != 'CART'")
    Long countActiveOrders();
}
