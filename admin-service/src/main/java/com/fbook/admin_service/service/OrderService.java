package com.fbook.admin_service.service;

import com.fbook.admin_service.dto.OrderDTO;
import com.fbook.admin_service.dto.OrderDetailDTO;
import com.fbook.admin_service.dto.OrderItemDTO;
import com.fbook.admin_service.exception.ResourceNotFoundException;
import com.fbook.admin_service.model.Order;
import com.fbook.admin_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    // Danh sách trạng thái hợp lệ
    private static final List<String> VALID_STATUSES = Arrays.asList(
            "PENDING", "CONFIRMED", "PROCESSING", "SHIPPING", "DELIVERED", "CANCELLED", "REFUNDED"
    );

    /**
     * Lấy danh sách đơn hàng với filter
     */
    @Transactional(readOnly = true)
    public Page<OrderDTO> getAllOrders(String status, String userName, Pageable pageable) {
        Specification<Order> spec = Specification.where(null);

        if (status != null && !status.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        if (userName != null && !userName.isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(root.get("user").get("userName"), "%" + userName + "%"));
        }

        return orderRepository.findAll(spec, pageable)
                .map(this::convertToDTO);
    }

    /**
     * Lấy chi tiết đơn hàng
     */
    @Transactional(readOnly = true)
    public OrderDetailDTO getOrderById(Long id) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        return convertToDetailDTO(order);
    }



    /**
     * Convert Order to OrderDTO
     */
    private OrderDTO convertToDTO(Order order) {
        return OrderDTO.builder()
                .orderId(order.getOrderId())
                .userName(order.getUser() != null ? order.getUser().getUserName() : null)
                .userFullName(order.getUser() != null ? order.getUser().getFullName() : null)
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .build();
    }

    /**
     * Convert Order to OrderDetailDTO
     */
    private OrderDetailDTO convertToDetailDTO(Order order) {
        List<OrderItemDTO> items = order.getOrderItems() != null ?
                order.getOrderItems().stream()
                        .map(item -> OrderItemDTO.builder()
                                .orderItemId(item.getId())
                                .bookId(item.getBook() != null ? item.getBook().getBookId() : null)
                                .bookTitle(item.getBook() != null ? item.getBook().getTitle() : null)
                                .quantity(item.getQuantity())
                                .price(item.getPrice())
                                .build())
                        .collect(Collectors.toList()) : null;

        return OrderDetailDTO.builder()
                .orderId(order.getOrderId())
                .userName(order.getUser() != null ? order.getUser().getUserName() : null)
                .userFullName(order.getUser() != null ? order.getUser().getFullName() : null)
                .userEmail(order.getUser() != null ? order.getUser().getEmail() : null)
                .userPhone(order.getUser() != null ? order.getUser().getPhone() : null)
                .userAddress(order.getUser() != null ? order.getUser().getAddress() : null)
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .items(items)
                .build();
    }
}