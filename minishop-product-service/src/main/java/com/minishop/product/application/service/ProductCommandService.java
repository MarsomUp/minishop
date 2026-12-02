package com.minishop.product.application.service;

import java.util.Objects;

import com.minishop.product.application.command.ChangeProductStatusCommand;
import com.minishop.product.application.command.CreateProductCommand;
import com.minishop.product.application.view.ProductView;
import com.minishop.product.domain.exception.InvalidProductException;
import com.minishop.product.domain.exception.ProductNotFoundException;
import com.minishop.product.domain.model.Money;
import com.minishop.product.domain.model.Product;
import com.minishop.product.domain.model.ProductId;
import com.minishop.product.domain.repository.ProductRepository;

public class ProductCommandService {
    private final ProductRepository productRepository;

    public ProductCommandService(ProductRepository productRepository) {
        this.productRepository = Objects.requireNonNull(productRepository);
    }

    public ProductView create(CreateProductCommand command) {
        Money money = Money.of(command.price());
        Product p = Product.create(command.name(), money, command.stock());
        Product saved = productRepository.save(p);
        return ProductViewConverter.toView(saved);
    }

    public ProductView changeStatus(ChangeProductStatusCommand command) {
        ProductId id = new ProductId(command.productId());
        Product p = productRepository.findById(id)
        .orElseThrow(() -> new ProductNotFoundException("not found product, id is:" + command.productId()));
        p.changeStatus(ProductStatusConverter.parseRequired(command.status()));
        Product saved = productRepository.save(p);
        return ProductViewConverter.toView(saved);
    }

}
