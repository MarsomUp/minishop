package com.minishop.product.application.service;

import com.minishop.product.domain.exception.InvalidProductException;
import com.minishop.product.domain.model.ProductStatus;

final class ProductStatusConverter {
    private static final String INVALID_STATUS_MESSAGE = "status must be ON_SALE or OFF_SHELF";

    private ProductStatusConverter() {
    }

    static ProductStatus parseOrNull(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        return parse(raw.trim());
    }

    static ProductStatus parseRequired(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidProductException(INVALID_STATUS_MESSAGE);
        }
        return parse(raw.trim());
    }

    // 只做转换，不处理空值；空值语义由两个公开方法各自决定
    private static ProductStatus parse(String normalized) {
        try {
            return ProductStatus.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new InvalidProductException(INVALID_STATUS_MESSAGE);
        }
    }
}
