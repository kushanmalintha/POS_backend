package com.example.pos.sale;

import lombok.Data;

@Data
public class CreateSaleItemRequest {

    private Long productId;
    private int quantity;
}
