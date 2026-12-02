package com.minishop.product.application.service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.minishop.product.application.view.ProductView;
import com.minishop.product.domain.exception.ProductNotFoundException;
import com.minishop.product.domain.model.Product;
import com.minishop.product.domain.model.ProductId;
import com.minishop.product.domain.model.ProductStatus;
import com.minishop.product.domain.repository.ProductRepository;

public class ProductQueryService {

    private final ProductRepository productRepository;

    public ProductQueryService(ProductRepository productRepository) {
        this.productRepository = Objects.requireNonNull(productRepository);
    }

    /**
     * 列举商品列表
     * TODO: 由仓储层SQL加 LIMIT 100限制
     * 
     * @param status 状态
     * @return 商品列表
     */
    public List<ProductView> list(String status) {
        ProductStatus pStatus = ProductStatusConverter.parseOrNull(status);
        List<Product> products = (pStatus == null) 
        ? this.productRepository.findAll() 
        : this.productRepository.findAllByStatus(pStatus);

        return products.stream().map(ProductViewConverter::toView).toList();
    }

    public ProductView get(long productId) {
        Optional<Product> p = this.productRepository.findById(new ProductId(productId));
        Product pro = p.orElseThrow(() -> new ProductNotFoundException("can not found the product: " + productId));
        return ProductViewConverter.toView(pro);
    }

    public List<ProductView> batchQuery(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        List<ProductId> pIds = ids.stream().map(ProductId::new).toList();
        List<Product> products = this.productRepository.findByIds(pIds);
        return products.stream().map(ProductViewConverter::toView).toList();
    }
}
