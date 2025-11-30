package com.bookshop.gift.entity;

import java.math.BigDecimal;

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
@Table(name = "order_gift_detail")
public class OrderGiftDetail {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "order_gift_detailid")
	private Long orderGiftDetailId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_giftid")
	@JsonIgnoreProperties({"orderGiftDetails", "user", "giftPackage", "hibernateLazyInitializer", "handler"})
	private OrderGift orderGift;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "book_id")
	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
	private Book book;

	private Integer quantity;

	@Column(precision = 12, scale = 2)
	private BigDecimal price;

	@Column(precision = 12, scale = 2)
	private BigDecimal subtotal;

	// Constructors
	public OrderGiftDetail() {
	}

	public OrderGiftDetail(OrderGift orderGift, Book book, Integer quantity, BigDecimal price, BigDecimal subtotal) {
		this.orderGift = orderGift;
		this.book = book;
		this.quantity = quantity;
		this.price = price;
		this.subtotal = subtotal;
	}

	// Getters and Setters
	public Long getOrderGiftDetailId() {
		return orderGiftDetailId;
	}

	public void setOrderGiftDetailId(Long orderGiftDetailId) {
		this.orderGiftDetailId = orderGiftDetailId;
	}

	public OrderGift getOrderGift() {
		return orderGift;
	}

	public void setOrderGift(OrderGift orderGift) {
		this.orderGift = orderGift;
	}

	public Book getBook() {
		return book;
	}

	public void setBook(Book book) {
		this.book = book;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(BigDecimal subtotal) {
		this.subtotal = subtotal;
	}
}
