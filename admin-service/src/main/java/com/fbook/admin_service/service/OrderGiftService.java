package com.fbook.admin_service.service;

import com.fbook.admin_service.dto.res.OrderGiftDetailResponse;
import com.fbook.admin_service.dto.res.OrderGiftListResponse;

import java.util.List;

public interface OrderGiftService {
    List<OrderGiftListResponse> getAllOrderGifts();
    OrderGiftDetailResponse getOrderGiftById(Long id);
    List<OrderGiftListResponse> getOrderGiftsByStatus(String status);
    List<OrderGiftListResponse> getOrderGiftsByUserId(Long userId);
}
