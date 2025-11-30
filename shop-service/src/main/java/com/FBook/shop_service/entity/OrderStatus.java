package com.FBook.shop_service.entity;

public enum OrderStatus {
    CART,        // giỏ hàng
    PENDING,     // chờ thanh toán
    PAID,        // đã thanh toán
    CANCELLED    // đã hủy
}
