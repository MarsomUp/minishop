package com.minishop.product.application.service;

import com.minishop.product.application.view.ProductView;
import com.minishop.product.domain.model.Product;

final class ProductViewConverter {

    static ProductView toView(Product product) {
        return new ProductView(
            product.id().value(), 
            product.name(), 
            product.price().asPlainString(), 
            product.stock(), 
            product.status().name()
        );
    }
}
