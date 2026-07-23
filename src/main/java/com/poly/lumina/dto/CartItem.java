package com.poly.lumina.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {
    private Long bookId;
    private String title;
    private String image;
    private BigDecimal price;
    private int quantity;
}
