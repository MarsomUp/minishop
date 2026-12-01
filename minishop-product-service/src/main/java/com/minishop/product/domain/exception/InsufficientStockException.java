package com.minishop.product.domain.exception;

/**
 * 库存超卖异常
 * InsufficientStockException
 */
public class InsufficientStockException extends DomainException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
