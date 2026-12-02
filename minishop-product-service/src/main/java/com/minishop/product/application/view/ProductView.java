package com.minishop.product.application.view;

/**
 * 产品View视图
 * View 的职责就是把领域类型抹平成可序列化的原语
 * ProductView
 * @param id 产品id
 * @param name 产品名称
 * @param price 产品价格，不再是Money对象
 * @param stock 产品库存
 * @param status 产品状态，为字符串的"ON_SALE"，不再是ProductStatus
 */
public record ProductView(
    long id,
    String name,
    String price,
    int stock,
    String status) {} 