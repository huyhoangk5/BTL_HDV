package com.bookshop.gift.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_gift")
public class OrderGift {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "order_giftid")
	private Long orderGiftId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@Column(name = "recipient_name")
	private String recipientName;

	@Column(name = "recipient_phone")
	private String recipientPhone;

	@Column(name = "recipient_address")
	private String recipientAddress;

	@Column(columnDefinition = "TEXT")
	private String message;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "gift_packageid")
	private GiftPackage giftPackage;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	@Column(name = "delivery_date")
	private LocalDateTime deliveryDate;

	@Column(name = "delivery_method")
	private String deliveryMethod;

	@Column(name = "gift_wrap_fee", precision = 10, scale = 2)
	private BigDecimal giftWrapFee;

	@Column(name = "shipping_fee", precision = 10, scale = 2)
	private BigDecimal shippingFee;

	@Column(name = "total_amount", precision = 12, scale = 2)
	private BigDecimal totalAmount;

	@Column
	private String status;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	@Column(name = "create_at")
	private LocalDateTime createAt;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	@Column(name = "paid_at")
	private LocalDateTime paidAt;

	@Column(name = "payment_method")
	private String paymentMethod;

	@Column(name = "transactionid")
	private String transactionId;

	@OneToMany(mappedBy = "orderGift", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OrderGiftDetail> orderGiftDetails = new ArrayList<>();

	// Constructors
	public OrderGift() {
	}

	// Getters and Setters
	public Long getOrderGiftId() {
		return orderGiftId;
	}

	public void setOrderGiftId(Long orderGiftId) {
		this.orderGiftId = orderGiftId;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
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

	public GiftPackage getGiftPackage() {
		return giftPackage;
	}

	public void setGiftPackage(GiftPackage giftPackage) {
		this.giftPackage = giftPackage;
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

	public BigDecimal getGiftWrapFee() {
		return giftWrapFee;
	}

	public void setGiftWrapFee(BigDecimal giftWrapFee) {
		this.giftWrapFee = giftWrapFee;
	}

	public BigDecimal getShippingFee() {
		return shippingFee;
	}

	public void setShippingFee(BigDecimal shippingFee) {
		this.shippingFee = shippingFee;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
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

	public List<OrderGiftDetail> getOrderGiftDetails() {
		return orderGiftDetails;
	}

	public void setOrderGiftDetails(List<OrderGiftDetail> orderGiftDetails) {
		this.orderGiftDetails = orderGiftDetails;
	}

	// Helper methods
	public void addOrderGiftDetail(OrderGiftDetail detail) {
		orderGiftDetails.add(detail);
		detail.setOrderGift(this);
	}

	public void removeOrderGiftDetail(OrderGiftDetail detail) {
		orderGiftDetails.remove(detail);
		detail.setOrderGift(null);
	}
}