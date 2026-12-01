package com.minishop.product.domain.model;

import com.minishop.product.domain.exception.InvalidProductException;

public record ProductId(long value) {

    public ProductId {
        if (value <= 0) {
            throw new InvalidProductException("ProductId must be greater than 0");
        }
    }
}
