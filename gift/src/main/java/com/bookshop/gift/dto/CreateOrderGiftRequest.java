package com.bookshop.gift.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class CreateOrderGiftRequest {

	@NotNull(message = "User ID is required")
	private Long userId;

	@NotBlank(message = "Recipient name is required")
	private String recipientName;

	@NotBlank(message = "Recipient phone is required")
	private String recipientPhone;

	@NotBlank(message = "Recipient address is required")
	private String recipientAddress;

	private String message;

	private Long giftPackageId;

	@NotNull(message = "Delivery date is required")
	private LocalDateTime deliveryDate;

	@NotBlank(message = "Delivery method is required")
	private String deliveryMethod;

	@NotEmpty(message = "Order items cannot be empty")
	private List<OrderItemRequest> items;

	// Constructors
	public CreateOrderGiftRequest() {
	}

	// Getters and Setters
	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getRecipientName() {
		return recipientName;
	}

	public void setRecipientName(String recipientName) {
		this.recipientName = recipientName;
	}

	public String getRecipientPhone() {
		return recipientPhone;
	}

	public void setRecipientPhone(String recipientPhone) {
		this.recipientPhone = recipientPhone;
	}

	public String getRecipientAddress() {
		return recipientAddress;
	}

	public void setRecipientAddress(String recipientAddress) {
		this.recipientAddress = recipientAddress;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Long getGiftPackageId() {
		return giftPackageId;
	}

	public void setGiftPackageId(Long giftPackageId) {
		this.giftPackageId = giftPackageId;
	}

	public LocalDateTime getDeliveryDate() {
		return deliveryDate;
	}

	public void setDeliveryDate(LocalDateTime deliveryDate) {
		this.deliveryDate = deliveryDate;
	}

	public String getDeliveryMethod() {
		return deliveryMethod;
	}

	public void setDeliveryMethod(String deliveryMethod) {
		this.deliveryMethod = deliveryMethod;
	}

	public List<OrderItemRequest> getItems() {
		return items;
	}

	public void setItems(List<OrderItemRequest> items) {
		this.items = items;
	}
}
