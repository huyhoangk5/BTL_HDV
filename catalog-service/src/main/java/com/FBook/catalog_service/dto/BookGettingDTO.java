package com.FBook.catalog_service.dto;

import java.math.BigDecimal;

public class BookGettingDTO {

    private Long bookId;

    private String title;
    private String author;
    private String category;
    private BigDecimal price;
    private Integer stock;
    private String description;
    private String coverImageUrl; // Tên trường Java dùng camelCase
    private BigDecimal rating;

    //constructor

    public BookGettingDTO(Long bookId, String title, String author, String category, BigDecimal price, Integer stock,String description, String coverImageUrl, BigDecimal rating) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.description = description;
        this.coverImageUrl = coverImageUrl;
        this.rating = rating;
    }

    //getter and setter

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

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }
}
