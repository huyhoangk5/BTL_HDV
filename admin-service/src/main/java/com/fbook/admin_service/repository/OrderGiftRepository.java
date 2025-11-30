package com.fbook.admin_service.repository;

import com.fbook.admin_service.model.OrderGift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderGiftRepository extends JpaRepository<OrderGift, Long> {

    // Tìm theo user
    List<OrderGift> findByUser_Id(Long userId);

    // Tìm theo status
    List<OrderGift> findByStatus(String status);

    // Tìm theo gift package
    List<OrderGift> findByGiftPackage_GiftPackageid(Long giftPackageId);

    // Tìm theo tên người nhận
    List<OrderGift> findByRecipientNameContainingIgnoreCase(String recipientName);

    // Tìm theo khoảng thời gian
    List<OrderGift> findByCreateAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Custom query - Lấy đơn hàng với đầy đủ thông tin
    @Query("SELECT og FROM OrderGift og " +
            "LEFT JOIN FETCH og.user " +
            "LEFT JOIN FETCH og.giftPackage " +
            "WHERE og.orderGiftid = :id")
    OrderGift findByIdWithDetails(@Param("id") Long id);

    // Tính tổng doanh thu trong khoảng thời gian
    @Query("SELECT COALESCE(SUM(og.totalAmount), 0.0) FROM OrderGift og " +
            "WHERE og.createAt BETWEEN :startDate AND :endDate " +
            "AND og.status IN ('PAID', 'COMPLETED', 'SHIPPING', 'DELIVERED', 'CONFIRMED', 'PROCESSING')")
    Double calculateRevenueBetweenDates(@Param("startDate") LocalDateTime startDate, 
                                        @Param("endDate") LocalDateTime endDate);

    // Doanh thu theo từng tháng (12 tháng gần nhất)
    @Query(value =
            "SELECT DATE_FORMAT(create_at, '%Y-%m') as month, " +
                    "COALESCE(SUM(total_amount), 0) as revenue " +
                    "FROM order_gift " +
                    "WHERE create_at >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
                    "AND status IN ('PAID', 'COMPLETED', 'SHIPPING', 'DELIVERED', 'CONFIRMED', 'PROCESSING') " +
                    "GROUP BY DATE_FORMAT(create_at, '%Y-%m') " +
                    "ORDER BY month",
            nativeQuery = true)
    List<Object[]> getMonthlyRevenueLast12Months();

    // Đếm đơn hàng theo trạng thái
    @Query("SELECT og.status, COUNT(og) FROM OrderGift og " +
            "GROUP BY og.status")
    List<Object[]> countOrdersByStatus();
}
