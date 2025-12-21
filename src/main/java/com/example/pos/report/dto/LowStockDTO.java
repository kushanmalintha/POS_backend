package com.example.pos.report.dto;

import lombok.*;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LowStockDTO {
    private Long id;
    private String name;
    private int stock;
}
