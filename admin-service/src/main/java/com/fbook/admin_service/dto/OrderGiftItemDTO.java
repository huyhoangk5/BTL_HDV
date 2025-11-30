package com.fbook.admin_service.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderGiftItemDTO {
    private Long detailId;
    private Long bookId;
    private String bookTitle;
    private String bookAuthor;
    private String bookCoverImage;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal subtotal;
}
