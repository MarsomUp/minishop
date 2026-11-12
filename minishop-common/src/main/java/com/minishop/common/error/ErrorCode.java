package com.minishop.common.error;

public enum ErrorCode {

    // 基础校验失败场景
    VALIDATION_FAILED(400, "Validation failed"),
    MISSING_USER_HEADER(400, "Missing user header"),
    INVALID_QUANTITY(400, "Invalid quantity"),
    INVALID_PRODUCT(400, "Invalid product"),
    INVALID_ORDER(400, "Invalid order"),

    // 404未找到场景
    PRODUCT_NOT_FOUND(404, "Product not found"),
    ORDER_NOT_FOUND(404, "Order not found"),
    CART_ITEM_NOT_FOUND(404, "Cart item not found"),

    // 409 冲突场景
    STOCK_INSUFFICIENT(409, "Insufficient stock"),
    PRODUCT_OFF_SHELF(409, "Product is off the shelf"),
    CART_EMPTY(409, "Cart is empty"),
    CART_ITEM_UNAVAILABLE(409, "Cart item is unavailable"),
    CART_ITEM_LIMIT_EXCEEDED(409, "Cart item limit exceeded"),
    ORDER_STATE_CONFLICT(409, "Order state conflict"),

    // 5xx服务异常场景
    STOCK_SERVICE_UNAVAILABLE(503, "Stock service is unavailable"),
    INTERNAL_ERROR(500, "Internal server error");


    private int httpStatus;
    private String defaultMessage;

    ErrorCode(int httpStatus, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
} 
