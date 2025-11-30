package com.bookshop.gift.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "payment")
public class Payment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "paymentid")
	private Long paymentId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_giftid")
	@JsonIgnoreProperties({"orderGiftDetails", "user", "giftPackage", "hibernateLazyInitializer", "handler"})
	private OrderGift orderGift;

	@Column(name = "order_id")
	private Long orderId;

	@Column(name = "transactionid")
	private String transactionId;

	@Column(name = "payment_method")
	private String paymentMethod;

	@Column
	private String status;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	@Column(name = "create_at")
	private LocalDateTime createAt;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	@Column(name = "paid_at")
	private LocalDateTime paidAt;

	// Constructors
	public Payment() {
	}

	public Payment(OrderGift orderGift, Long orderId, String transactionId, String paymentMethod, String status,
			LocalDateTime createAt, LocalDateTime paidAt) {
		this.orderGift = orderGift;
		this.orderId = orderId;
		this.transactionId = transactionId;
		this.paymentMethod = paymentMethod;
		this.status = status;
		this.createAt = createAt;
		this.paidAt = paidAt;
	}

	// Getters and Setters
	public Long getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(Long paymentId) {
		this.paymentId = paymentId;
	}

	public OrderGift getOrderGift() {
		return orderGift;
	}

	public void setOrderGift(OrderGift orderGift) {
		this.orderGift = orderGift;
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getCreateAt() {
		return createAt;
	}

	public void setCreateAt(LocalDateTime createAt) {
		this.createAt = createAt;
	}

	public LocalDateTime getPaidAt() {
		return paidAt;
	}

	public void setPaidAt(LocalDateTime paidAt) {
		this.paidAt = paidAt;
	}
}