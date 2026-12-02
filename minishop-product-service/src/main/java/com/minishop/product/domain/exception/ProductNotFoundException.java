package com.minishop.product.domain.exception;

public class ProductNotFoundException extends DomainException{

    public ProductNotFoundException(String msg) {
        super(msg);
    }
}
