package com.FBook.catalog_service.entity;

import jakarta.persistence.*;
import org.antlr.v4.runtime.misc.NotNull;

import java.math.BigDecimal;

@Entity
@Table(name = "book")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bookId")
    private Long bookId;

    @NotNull
    @Column(name = "title", length = 255)
    private String title;
    @NotNull
    @Column(name = "author", length = 255)
    private String author;
    @Column(name = "category", length = 100)
    private String category;
    @NotNull
    @Column(name = "price", precision = 12, scale = 2)
    private BigDecimal price;
    @NotNull
    @Column(name = "stock")
    private Integer stock;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @Column(name = "coverImageURL", length = 255)
    private String coverImageUrl;
    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating;
    //Constructor
    public Book(){

    }

    public Book(Long bookId, String title, String author, String category, BigDecimal price, Integer stock, String description, String coverImageUrl, BigDecimal rating) {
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

    // Getters and setters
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