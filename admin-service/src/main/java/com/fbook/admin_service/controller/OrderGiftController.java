package com.fbook.admin_service.controller;

import com.fbook.admin_service.dto.res.OrderGiftDetailResponse;
import com.fbook.admin_service.dto.res.OrderGiftListResponse;
import com.fbook.admin_service.service.OrderGiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/order-gifts")
@RequiredArgsConstructor
public class OrderGiftController {

    private final OrderGiftService orderGiftService;

    // GET: Lấy tất cả Order Gifts
    @GetMapping
    public ResponseEntity<List<OrderGiftListResponse>> getAllOrderGifts(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long userId) {

        List<OrderGiftListResponse> orderGifts;

        if (status != null && !status.isEmpty()) {
            orderGifts = orderGiftService.getOrderGiftsByStatus(status);
        } else if (userId != null) {
            orderGifts = orderGiftService.getOrderGiftsByUserId(userId);
        } else {
            orderGifts = orderGiftService.getAllOrderGifts();
        }

        return ResponseEntity.ok(orderGifts);
    }

    // GET: Lấy Order Gift chi tiết theo ID
    @GetMapping("/{id}")
    public ResponseEntity<OrderGiftDetailResponse> getOrderGiftById(@PathVariable Long id) {
        OrderGiftDetailResponse orderGift = orderGiftService.getOrderGiftById(id);
        return ResponseEntity.ok(orderGift);
    }
}
