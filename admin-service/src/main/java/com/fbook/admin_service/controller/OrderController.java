package com.fbook.admin_service.controller;

import com.fbook.admin_service.dto.OrderDTO;
import com.fbook.admin_service.dto.OrderDetailDTO;
import com.fbook.admin_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * Lấy danh sách tất cả đơn hàng (có phân trang và filter)
     */
    @GetMapping
    public ResponseEntity<Page<OrderDTO>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String userName,
            Pageable pageable
    ) {
        Page<OrderDTO> orders = orderService.getAllOrders(status, userName, pageable);
        return ResponseEntity.ok(orders);
    }

    /**
     * Lấy chi tiết một đơn hàng
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailDTO> getOrderById(@PathVariable Long id) {
        OrderDetailDTO order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }


}