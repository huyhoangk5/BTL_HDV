package com.fbook.admin_service.service;

import com.fbook.admin_service.dto.DashboardStats;
import com.fbook.admin_service.dto.MonthlyRevenue;
import com.fbook.admin_service.dto.OrderStatusCount;
import com.fbook.admin_service.model.Order;
import com.fbook.admin_service.repository.BookRepository;
import com.fbook.admin_service.repository.OrderRepository;
import com.fbook.admin_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final com.fbook.admin_service.repository.OrderGiftRepository orderGiftRepository;

    /**
     * Lấy thống kê tổng quan Dashboard
     */
    public DashboardStats getDashboardStats() {
        // 1. Đếm tổng số sách
        Long totalBooks = bookRepository.count();

        // 2. Đếm tổng số đơn hàng (bao gồm cả đơn thường và đơn quà tặng)
        Long totalOrders = orderRepository.countActiveOrders();
        Long totalOrderGifts = orderGiftRepository.count();
        Long combinedOrders = totalOrders + totalOrderGifts;

        // 3. Đếm tổng số người dùng
        Long totalUsers = userRepository.count();

        // 4. Doanh thu tháng hiện tại (bao gồm cả đơn thường và đơn quà tặng)
        LocalDateTime startOfMonth = YearMonth.now().atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = YearMonth.now().atEndOfMonth().atTime(23, 59, 59);
        
        Double orderRevenue = orderRepository.calculateRevenueBetweenDates(
                startOfMonth, endOfMonth
        );
        Double giftRevenue = orderGiftRepository.calculateRevenueBetweenDates(
                startOfMonth, endOfMonth
        );
        Double monthlyRevenue = (orderRevenue != null ? orderRevenue : 0.0) + 
                                (giftRevenue != null ? giftRevenue : 0.0);

        // 5. Doanh thu tháng trước để tính % thay đổi
        LocalDateTime startOfLastMonth = YearMonth.now().minusMonths(1).atDay(1).atStartOfDay();
        LocalDateTime endOfLastMonth = YearMonth.now().minusMonths(1).atEndOfMonth().atTime(23, 59, 59);
        
        Double lastOrderRevenue = orderRepository.calculateRevenueBetweenDates(
                startOfLastMonth, endOfLastMonth
        );
        Double lastGiftRevenue = orderGiftRepository.calculateRevenueBetweenDates(
                startOfLastMonth, endOfLastMonth
        );
        Double lastMonthRevenue = (lastOrderRevenue != null ? lastOrderRevenue : 0.0) + 
                                  (lastGiftRevenue != null ? lastGiftRevenue : 0.0);

        // 6. Tính % thay đổi
        Integer changePercent = 0;
        if (lastMonthRevenue != null && lastMonthRevenue > 0) {
            changePercent = (int) (((monthlyRevenue - lastMonthRevenue) / lastMonthRevenue) * 100);
        }

        return new DashboardStats(
                totalBooks,
                combinedOrders,
                totalUsers,
                monthlyRevenue,
                changePercent
        );
    }

    /**
     * Lấy doanh thu theo tháng (12 tháng gần nhất) - Bao gồm cả đơn thường và đơn quà tặng
     */
    public List<MonthlyRevenue> getMonthlyRevenue() {
        // Lấy doanh thu đơn thường
        List<Object[]> orderResults = orderRepository.getMonthlyRevenueLast12Months();
        
        // Lấy doanh thu đơn quà tặng
        List<Object[]> giftResults = orderGiftRepository.getMonthlyRevenueLast12Months();
        
        // Gộp doanh thu theo tháng
        java.util.Map<String, Double> revenueMap = new java.util.HashMap<>();
        
        // Thêm doanh thu đơn thường
        for (Object[] row : orderResults) {
            String month = (String) row[0];
            Double revenue = ((Number) row[1]).doubleValue();
            revenueMap.put(month, revenue);
        }
        
        // Cộng thêm doanh thu đơn quà tặng
        for (Object[] row : giftResults) {
            String month = (String) row[0];
            Double revenue = ((Number) row[1]).doubleValue();
            revenueMap.merge(month, revenue, Double::sum);
        }
        
        // Chuyển về List và sắp xếp theo tháng
        return revenueMap.entrySet().stream()
                .map(entry -> new MonthlyRevenue(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> a.getMonth().compareTo(b.getMonth()))
                .collect(Collectors.toList());
    }

    /**
     * Đếm đơn hàng theo trạng thái - Bao gồm cả đơn thường và đơn quà tặng
     */
    public List<OrderStatusCount> getOrderStatusCount() {
        // Lấy số lượng đơn thường
        List<Object[]> orderResults = orderRepository.countOrdersByStatus();
        
        // Lấy số lượng đơn quà tặng
        List<Object[]> giftResults = orderGiftRepository.countOrdersByStatus();
        
        // Gộp số lượng theo status
        java.util.Map<String, Long> statusMap = new java.util.HashMap<>();
        
        // Thêm đơn thường
        for (Object[] row : orderResults) {
            String status = (String) row[0];
            Long count = ((Number) row[1]).longValue();
            statusMap.put(status, count);
        }
        
        // Cộng thêm đơn quà tặng
        for (Object[] row : giftResults) {
            String status = (String) row[0];
            Long count = ((Number) row[1]).longValue();
            statusMap.merge(status, count, Long::sum);
        }
        
        // Chuyển về List
        return statusMap.entrySet().stream()
                .map(entry -> new OrderStatusCount(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }


}
