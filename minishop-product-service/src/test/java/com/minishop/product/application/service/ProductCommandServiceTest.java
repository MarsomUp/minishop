package com.minishop.product.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.minishop.product.application.command.ChangeProductStatusCommand;
import com.minishop.product.application.command.CreateProductCommand;
import com.minishop.product.application.view.ProductView;
import com.minishop.product.domain.exception.InvalidProductException;
import com.minishop.product.domain.exception.ProductNotFoundException;
import com.minishop.product.domain.model.Money;
import com.minishop.product.domain.model.Product;
import com.minishop.product.domain.model.ProductId;
import com.minishop.product.domain.model.ProductStatus;
import com.minishop.product.domain.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
public class ProductCommandServiceTest {

    @Mock 
    ProductRepository productRepository;

    @InjectMocks 
    ProductCommandService productCommandService;

    @Test
    @DisplayName("测试正常创建")
    void testCreate() {
        CreateProductCommand command = new CreateProductCommand("xiaomi", "200.00", 10);
        when(productRepository.save(any()))
        .thenAnswer(invocation -> {
            Product passed = invocation.getArgument(0);
            passed.assignId(1);
            return passed; 
        });
        ProductView pv = productCommandService.create(command);
        verify(productRepository).save(any());
        assertThat(pv.name()).isEqualTo("xiaomi");
        assertThat(pv.price()).isEqualTo("200.00");
        assertThat(pv.stock()).isEqualTo(10);
        assertThat(pv.status()).isEqualTo("ON_SALE");
    }

    @Test
    @DisplayName("创建时名称会被 trim")
    void testCreateTrimsName() {
        // 用 thenAnswer 的写法
        when(productRepository.save(any())).thenAnswer(invocation -> {
            Product passed = invocation.getArgument(0);
            passed.assignId(1);
            return passed;
        });
        ProductView pv = productCommandService.create(new CreateProductCommand("  xiaomi  ", "200.00", 10));
        assertThat(pv.name()).isEqualTo("xiaomi");
    }

    @Test
    @DisplayName("测试价格为0")
    void testCreatePriceIsZero() {
        CreateProductCommand command = new CreateProductCommand("xiaomi", "0", 10);
        assertThatThrownBy(() -> {
            productCommandService.create(command);
        }).isInstanceOf(InvalidProductException.class);
        verify(productRepository, never()).save(any());
    }

    @Test 
    @DisplayName("测试名称为空")
    void testCreateNameIsNull() {
        CreateProductCommand command = new CreateProductCommand("", "2.00", 10);
        assertThatThrownBy(() -> {
            productCommandService.create(command);
        }).isInstanceOf(InvalidProductException.class);
        verify(productRepository, never()).save(any());
    }

    @Test 
    @DisplayName("测试改状态成功")
    void testChangeStatusSuccess() {
        ChangeProductStatusCommand cpsc = new ChangeProductStatusCommand(1L, "OFF_SHELF");
        Product p = Product.create("xiaomi", Money.of(100), 10);
        p.assignId(1);
        when(productRepository.findById(any())).thenReturn(Optional.of(p));
        when(productRepository.save(p)).thenReturn(p);
        ProductView pv = productCommandService.changeStatus(cpsc);
        verify(productRepository).save(p);
        assertThat(pv.status()).isEqualTo("OFF_SHELF");
    }

    @Test 
    @DisplayName("测试商品不存在")
    void testProductNotFoundWhenChangeStatus() {
        ChangeProductStatusCommand cpsc = new ChangeProductStatusCommand(1L, "OFF_SHELF");
        when(productRepository.findById(new ProductId(1))).thenReturn(Optional.empty());
        assertThatThrownBy(() -> {
            productCommandService.changeStatus(cpsc);
        }).isInstanceOf(ProductNotFoundException.class);
        verify(productRepository, never()).save(any());
    }

    @ParameterizedTest
    @DisplayName("测试状态字符串非法")
    @NullAndEmptySource
    @ValueSource(strings = {"SOLD_OUT", " "})
    void testInvalidStatusWhenChangeStatus(String status) {
        ChangeProductStatusCommand cpsc = new ChangeProductStatusCommand(1L, status);
        Product p = Product.create("xiaomi", Money.of(100), 10);
        p.assignId(1);
        when(productRepository.findById(any())).thenReturn(Optional.of(p));
        assertThatThrownBy(() -> {
            productCommandService.changeStatus(cpsc);
        }).isInstanceOf(InvalidProductException.class);
        verify(productRepository, never()).save(any());
    }
}

