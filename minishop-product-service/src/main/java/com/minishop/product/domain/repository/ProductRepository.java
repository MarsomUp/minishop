package com.minishop.product.domain.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.minishop.product.domain.model.Product;
import com.minishop.product.domain.model.ProductId;
import com.minishop.product.domain.model.ProductStatus;

/**
 * 商品仓储接口
 * ProductRepository
 */
public interface ProductRepository {

    /**
     * 根据ID查找商品
     * @param id 商品ID，传ProductId
     * @return 商品，不存在时为空
     */
    Optional<Product> findById(ProductId id);

    /**
     * 查询所以产品
     * @return 商品列表
     */
    List<Product> findAll();

    List<Product> findAllByStatus(ProductStatus status);

    Product save(Product product);

    /**
     * 原子扣减库存：一条带条件的 UPDATE，由数据库保证不超卖。
     *
     * 影响 1 行 → 成功；影响 0 行 → 抛 InsufficientStockException。
     *
     * 注意：调用方应当已经通过聚合（Product.deduct）做过规则校验，
     * 以便拿到精确的异常原因（已下架 / 库存不足）。本方法只负责并发兜底。
     */
    void deductStock(ProductId id, int quantity);

    List<Product> findByIds(Collection<ProductId> ids);
    
}
