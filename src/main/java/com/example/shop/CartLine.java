package com.example.shop;

import java.math.BigDecimal;

public record CartLine(Product product, int quantity) {
    public BigDecimal total() {
        return product.price().multiply(BigDecimal.valueOf(quantity));
    }
}
