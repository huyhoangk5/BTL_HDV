package com.bookshop.gift.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreatePaymentRequest {

	@NotNull(message = "Order Gift ID is required")
	private Long orderGiftId;

	@NotBlank(message = "Payment method is required")
	private String paymentMethod;

	private String transactionId; // Optional - will be generated if not provided

	// Constructors
	public CreatePaymentRequest() {
	}

	// Getters and Setters
	public Long getOrderGiftId() {
		return orderGiftId;
	}

	public void setOrderGiftId(Long orderGiftId) {
		this.orderGiftId = orderGiftId;
	}

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}
}
