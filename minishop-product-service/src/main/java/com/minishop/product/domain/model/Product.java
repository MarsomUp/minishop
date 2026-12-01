package com.minishop.product.domain.model;

import com.minishop.product.domain.exception.InsufficientStockException;
import com.minishop.product.domain.exception.InvalidProductException;
import com.minishop.product.domain.exception.InvalidQuantityException;
import com.minishop.product.domain.exception.ProductOffShelfException;

public final class Product {

    private ProductId id;
    private String name;
    private Money price;
    private int stock;
    private ProductStatus status;

    private static final int STOCK_MIN = 0;
    private static final int STOCK_MAX = 999999;
    private static final int QUANTITY_MIN = 1;
    private static final int QUANTITY_MAX = 99;

    private Product(String name, Money price, int stock) {
        this.id = null;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.status = ProductStatus.ON_SALE;
    }

    public static Product create(String name, Money price, int stock) {
        String trimmed = (name == null) ? "" : name.trim();
        if (trimmed.isEmpty() || trimmed.length() > 100) {
            throw new InvalidProductException("name must be 1-100 chars after trim");
        }
        if (price == null || !price.isPositive()) {
            throw new InvalidProductException("product price must be positive");
        }
        if (stock < STOCK_MIN || stock > STOCK_MAX) {
            throw new InvalidProductException("product stock must in [0,999999]");
        }
        return new Product(trimmed, price, stock);
    }

    /**
     * 修改价格
     * @param newPrice 新的价格
     */
    public void changePrice(Money newPrice) {
        if (newPrice == null || !newPrice.isPositive()) {
            throw new InvalidProductException("price must not be null and must be positive");
        }
        this.price = newPrice;
    }

    /**
     * 扣减库存
     * @param quantity 商品数量
     */
    public void deduct(int quantity) {
        if (this.status != ProductStatus.ON_SALE) {
            throw new ProductOffShelfException("product:" + name + " status is not on sale");
        }
        if (quantity < QUANTITY_MIN || quantity > QUANTITY_MAX) {
            throw new InvalidQuantityException("must in[1, 99] deduct one times");
        }
        if (quantity > this.stock) {
            throw new InsufficientStockException("insufficient stock");
        }
        this.stock = this.stock - quantity;
    }

    /**
     * 还原库存
     * @param quantity 商品数量
     */
    public void restore(int quantity) {
        if (quantity < QUANTITY_MIN || quantity > QUANTITY_MAX) {
            throw new InvalidQuantityException("must in[1, 99] restore one times");
        }
        if (this.stock + quantity > STOCK_MAX) {
            throw new InvalidQuantityException("invalid quantity on restore");
        }
        this.stock = this.stock + quantity;
    }

    /**
     * 修改商品状态
     * @param target 目标状态，要保持幂等，同状态修改，直接通过
     */
    public void changeStatus(ProductStatus target) {
        if (target == null) {
            throw new InvalidProductException("product status can not be null");
        }
        this.status = target;
    }

    /**
     * 给商品分配ID
     * @param generatedId 待分配的ID
     */
    public void assignId(long generatedId) {
        if (this.id != null) {
            throw new IllegalStateException("the product already has an id, cannot assign again");
        }
        this.id = new ProductId(generatedId);
    }

    public ProductId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Money price() {
        return price;
    }

    public int stock() {
        return stock;
    }

    public ProductStatus status() {
        return status;
    }

    @Override
    public String toString() {
        return "Product [id=" + id + ", name=" + name + ", price=" + price + ", stock=" + stock + ", status=" + status
                + "]";
    }
    
}
