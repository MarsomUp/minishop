package com.minishop.common.error;

public enum ErrorCode {

    // 基础校验失败场景
    VALIDATION_FAILED(400, "校验失败"),
    MISSING_USER_HEADER(400, "缺少X-User-Id头部信息"),
    INVALID_QUANTITY(400, "无效的数量"),
    INVALID_PRODUCT(400, "无效的商品"),
    INVALID_ORDER(400, "无效的订单"),

    // 404未找到场景
    PRODUCT_NOT_FOUND(404, "商品未找到"),
    ORDER_NOT_FOUND(404, "订单未找到"),
    CART_ITEM_NOT_FOUND(404, "购物车商品未找到"),

    // 409 冲突场景
    STOCK_INSUFFICIENT(409, "库存不足"),
    PRODUCT_OFF_SHELF(409, "商品已下架"),
    CART_EMPTY(409, "购物车为空"),
    CART_ITEM_UNAVAILABLE(409, "购物车商品不可用"),
    CART_ITEM_LIMIT_EXCEEDED(409, "购物车商品数量超出限制"),
    ORDER_STATE_CONFLICT(409, "订单当前状态不允许该操作"),

    // 5xx服务异常场景
    STOCK_SERVICE_UNAVAILABLE(503, "库存服务不可用"),
    INTERNAL_ERROR(500, "内部服务器错误");


    private final int httpStatus;
    private final String defaultMessage;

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
