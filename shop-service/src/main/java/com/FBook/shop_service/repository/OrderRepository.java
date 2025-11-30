package com.FBook.shop_service.repository;

import com.FBook.shop_service.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdAndStatus(Long userId, com.FBook.shop_service.entity.OrderStatus status);
    List<Order> findByUserId(Long userId);
}
