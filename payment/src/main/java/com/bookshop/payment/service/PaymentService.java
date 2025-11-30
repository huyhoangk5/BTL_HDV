package com.bookshop.payment.service;

import com.bookshop.payment.DTO.PaymentResDTO;

import java.io.UnsupportedEncodingException;

public interface PaymentService {
    PaymentResDTO createPaymentUrl(Long amount, String orderInfo, String orderId) throws UnsupportedEncodingException;
    boolean verifyPaymentResponse(String vnpSecureHash, String queryString);
}
