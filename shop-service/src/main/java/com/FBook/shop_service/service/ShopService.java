package com.FBook.shop_service.service;

import com.FBook.shop_service.entity.*;
import com.FBook.shop_service.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShopService {

    private final OrderRepository orderRepository;

    public ShopService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Lấy đơn hàng theo id
    public Order getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order không tồn tại"));
    }

    // Đổi trạng thái đơn hàng sang PENDING
    public Order markPending(Long orderId) {
        Order order = getOrder(orderId);
        if (order.getStatus() != OrderStatus.CART) {
            throw new RuntimeException("Chỉ có giỏ hàng mới được chuyển sang PENDING");
        }
        order.setStatus(OrderStatus.PENDING);
        return orderRepository.save(order);
    }

    // Đổi trạng thái đơn hàng sang PAID
    public Order confirmPayment(Long orderId) {
        Order order = getOrder(orderId);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Chỉ đơn hàng PENDING mới được thanh toán");
        }
        order.setStatus(OrderStatus.PAID);
        return orderRepository.save(order);
    }

    // Hủy đơn hàng
    public Order cancelOrder(Long orderId) {
        Order order = getOrder(orderId);
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    // Lấy giỏ hàng hiện tại của user (status = CART)
    public Order getCart(Long userId) {
        List<Order> carts = orderRepository.findByUserIdAndStatus(userId, OrderStatus.CART);
        return carts.isEmpty() ? null : carts.get(0);
    }

    // Thêm sách vào giỏ hàng
    public Order addToCart(Long userId, OrderItem item) {
        Order cart = getCart(userId);
        if (cart == null) {
            cart = new Order();
            cart.setUserId(userId);
            cart.setOrderDate(LocalDateTime.now());
            cart.setStatus(OrderStatus.CART);
            cart.setTotalAmount(BigDecimal.ZERO);
        }

        item.setOrder(cart);
        cart.getItems().add(item);

        // cập nhật tổng tiền
        BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        cart.setTotalAmount(cart.getTotalAmount().add(itemTotal));

        return orderRepository.save(cart);
    }

    // Checkout: đổi giỏ hàng thành đơn hàng PENDING
    public Order checkout(Long userId) {
        Order cart = getCart(userId);
        if (cart == null) {
            throw new RuntimeException("Không có giỏ hàng để checkout");
        }
        cart.setStatus(OrderStatus.PENDING);
        return orderRepository.save(cart);
    }
}
