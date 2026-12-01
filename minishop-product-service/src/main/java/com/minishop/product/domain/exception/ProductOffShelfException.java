package com.minishop.product.domain.exception;

/**
 * 商品状态已关闭异常类
 * ProductOffShelfException
 */
public class ProductOffShelfException extends DomainException {

    public ProductOffShelfException(String message) {
        super(message);
    }

}
