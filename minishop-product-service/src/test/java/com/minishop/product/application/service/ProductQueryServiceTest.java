package com.minishop.product.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.minishop.product.application.view.ProductView;
import com.minishop.product.domain.exception.InvalidProductException;
import com.minishop.product.domain.exception.ProductNotFoundException;
import com.minishop.product.domain.model.Money;
import com.minishop.product.domain.model.Product;
import com.minishop.product.domain.model.ProductId;
import com.minishop.product.domain.model.ProductStatus;
import com.minishop.product.domain.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
public class ProductQueryServiceTest {

    @Mock 
    ProductRepository productRepository;

    @InjectMocks 
    ProductQueryService productQueryService;

    @Test 
    @DisplayName("测试当传入空Status时，调用的为查询全部")
    void testListNull() {
        productQueryService.list(null);
        verify(productRepository).findAll();
        verify(productRepository, never()).findAllByStatus(any());
    }

    @Test 
    @DisplayName("测试传入非法的状态值")
    void testListInvalidStatus() {
        assertThatThrownBy(() -> {
            productQueryService.list("ABC");
        }).isInstanceOf(InvalidProductException.class);
    }

    @Test 
    @DisplayName("测试传入正常的状态值")
    void testListOnStatus() {
        productQueryService.list(ProductStatus.ON_SALE.name());
        verify(productRepository).findAllByStatus(ProductStatus.ON_SALE);
        verify(productRepository, never()).findAll();
    }

    @Test 
    @DisplayName("测试查询返回空")
    void testListEmpty() {
        when(productRepository.findAll()).thenReturn(new ArrayList<>());
        List<ProductView> result = productQueryService.list(null);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("list 把聚合正确映射成 View")
    void testListMapping() {
        Product p1 = Product.create("a", Money.of("99.00"), 5);
        p1.assignId(1);
        Product p2 = Product.create("b", Money.of("20.50"), 0);
        p2.assignId(2);
        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        List<ProductView> result = productQueryService.list(null);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(ProductView::id).containsExactly(1L, 2L);
        assertThat(result.get(0).price()).isEqualTo("99.00");   // Money 归一化透传
        assertThat(result.get(1).stock()).isZero();
        assertThat(result.get(0).status()).isEqualTo("ON_SALE");
    }

    @Test 
    @DisplayName("测试返回值为字符串对象")
    void testGetSuccess() {
        Product p = Product.create("xiaomi", Money.of(2000), 10);
        p.assignId(1);
        when(productRepository.findById(new ProductId(1))).thenReturn(Optional.of(p));
        ProductView pv = productQueryService.get(1);
        assertThat(pv.id()).isEqualTo(1L);
        assertThat(pv.name()).isEqualTo("xiaomi");
        assertThat(pv.price()).isEqualTo("2000.00");
        assertThat(pv.stock()).isEqualTo(10);
        assertThat(pv.status()).isEqualTo("ON_SALE");
    }

    @Test 
    @DisplayName("测试Get未命中")
    void testGetNull() {
        when(productRepository.findById(new ProductId(1))).thenReturn(Optional.empty());
        assertThatThrownBy(() -> {
            productQueryService.get(1);
        }).isInstanceOf(ProductNotFoundException.class);
    }

    @Test 
    @DisplayName("测试批量查询，命中部分")
    void testBatchQuery() {
        List<ProductId> idList = new ArrayList<>();
        idList.add(new ProductId(1));
        idList.add(new ProductId(2));
        idList.add(new ProductId(3));

        List<Product> pList = new ArrayList<>();
        Product p1 = Product.create("a", Money.of(200), 10);
        p1.assignId(1);
        Product p2 = Product.create("b", Money.of(300), 4);
        p2.assignId(3);
        pList.add(p1);
        pList.add(p2);

        when(productRepository.findByIds(idList)).thenReturn(pList);
        List<ProductView> pviews = productQueryService.batchQuery(Arrays.asList(1L, 2L, 3L));
        assertThat(pviews).hasSize(2);
        assertThat(pviews).extracting(ProductView::id).containsExactlyInAnyOrder(1L, 3L);
    }


    @Test
    @DisplayName("status 前后带空格也能识别")
    void testListStatusWithPadding() {
        when(productRepository.findAllByStatus(ProductStatus.ON_SALE)).thenReturn(List.of());

        List<ProductView> result = productQueryService.list("  ON_SALE  ");

        assertThat(result).isEmpty();                                  // 没抛异常
        verify(productRepository).findAllByStatus(ProductStatus.ON_SALE);  // 且走对了分支
    }

    @Test
    void testBatchQueryNull() {
        assertThat(productQueryService.batchQuery(null)).isEmpty();
        verify(productRepository, never()).findByIds(any());     // 关键：不该白查一次库
    }

    @Test
    void testBatchQueryEmpty() {
        assertThat(productQueryService.batchQuery(List.of())).isEmpty();
        verify(productRepository, never()).findByIds(any());
    }

}
