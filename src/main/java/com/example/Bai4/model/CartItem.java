package com.example.Bai4.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {

    private Integer productId;
    private String name;
    private String image;
    private Long price;
    private Integer quantity;

    public Long getTotalPrice() {
        return price * quantity;
    }
}
