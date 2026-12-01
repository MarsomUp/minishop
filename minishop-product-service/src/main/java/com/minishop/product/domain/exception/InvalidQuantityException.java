package com.minishop.product.domain.exception;

/**
 * 无效商品数量异常
 * InvalidQuantityException
 */
public class InvalidQuantityException extends DomainException {

    public InvalidQuantityException(String message) {
        super(message);
    }
}
