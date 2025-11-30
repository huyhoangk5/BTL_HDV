package com.bookshop.gift.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "book")
public class Book {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "book_id")
	private Long bookId;

	@Column(length = 255)
	private String title;

	@Column(length = 255)
	private String author;

	@Column(length = 100)
	private String category;

	@Column(precision = 12, scale = 2)
	private BigDecimal price;

	private Integer stock;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Column(name = "cover_imageurl", length = 255)
	private String coverImageURL;

	@Column(precision = 3, scale = 2)
	private BigDecimal rating;

	// Constructors
	public Book() {
	}

	public Book(Long bookId, String title, String author, String category, BigDecimal price, Integer stock,
			String description, String coverImageURL, BigDecimal rating) {
		this.bookId = bookId;
		this.title = title;
		this.author = author;
		this.category = category;
		this.price = price;
		this.stock = stock;
		this.description = description;
		this.coverImageURL = coverImageURL;
		this.rating = rating;
	}

	// Getters and Setters
	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public Integer getStock() {
		return stock;
	}

	public void setStock(Integer stock) {
		this.stock = stock;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getCoverImageURL() {
		return coverImageURL;
	}

	public void setCoverImageURL(String coverImageURL) {
		this.coverImageURL = coverImageURL;
	}

	public BigDecimal getRating() {
		return rating;
	}

	public void setRating(BigDecimal rating) {
		this.rating = rating;
	}
}