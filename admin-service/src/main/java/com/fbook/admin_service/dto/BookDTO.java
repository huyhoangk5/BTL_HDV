package com.fbook.admin_service.dto;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class BookDTO {
    private Long bookId;
    private String title;
    private String author;
    private String category;
    private BigDecimal price;
    private Integer stock;
    private BigDecimal rating;
    private String description;
    private String coverImageurl;
}
