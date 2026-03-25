package com.caipu.dto;

import lombok.Data;

@Data
public class AddCartRequest {
    private Long dishId;
    private Integer quantity = 1;
}
