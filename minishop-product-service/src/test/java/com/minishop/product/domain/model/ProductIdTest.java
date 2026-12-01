package com.minishop.product.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.minishop.product.domain.exception.InvalidProductException;

public class ProductIdTest {

    @ParameterizedTest 
    @DisplayName("测试正常构建ID")
    @ValueSource(ints = {1, 999})
    void testCreateProductId(int id) {
        assertThat(new ProductId(id).value()).isEqualTo(id);
    }

    @ParameterizedTest 
    @DisplayName("测试构建无效ID")
    @ValueSource(ints = {0, -1})
    void testCreateInvalidProductId(int id) {
        assertThatThrownBy(() -> {
            new ProductId(id);
        }).isInstanceOf(InvalidProductException.class);
    }
}
