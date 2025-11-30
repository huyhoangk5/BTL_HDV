package com.bookshop.payment.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentRequestDTO {
    private Long amount;
    private String orderInfo;
    private String orderId;
    private String bankCode;
}
