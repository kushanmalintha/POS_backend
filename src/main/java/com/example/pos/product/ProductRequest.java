package com.example.pos.product;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductRequest {
    private String name;
    private BigDecimal price;
    private int stock;
    private Long categoryId;  // now just the ID
}
