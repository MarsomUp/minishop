package com.minishop.product.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.minishop.product.domain.exception.InsufficientStockException;
import com.minishop.product.domain.exception.InvalidProductException;
import com.minishop.product.domain.exception.InvalidQuantityException;
import com.minishop.product.domain.exception.ProductOffShelfException;

public class ProductTest {

    /**
     * 分组测试，专门测试创建
     * Create
     */
    @Nested class Create {

        @Test 
        @DisplayName("测试正常创建")
        void testCreateProduct() {
            Product product = Product.create("xiaomi", Money.of(3000), 1000);
            assertThat(product.status()).isEqualTo(ProductStatus.ON_SALE);
            assertThat(product.id()).isNull();
            assertThat(product.name()).isEqualTo("xiaomi");
            assertThat(product.price()).isEqualTo(Money.of(3000));
            assertThat(product.stock()).isEqualTo(1000);
        }

        @Test 
        @DisplayName("测试创建时名称前后带空格")
        void testCreateNameHasTrim() {
            Product product = Product.create(" keyboard ", Money.of(3000), 1000);
            assertThat(product.name()).isEqualTo("keyboard");
        }

        @Test 
        @DisplayName("测试创建时名称为null")
        void testCreateNameIsNull() {
            assertThatThrownBy(() -> {
                Product.create(null, Money.of(3000), 1000);
            }).isInstanceOf(InvalidProductException.class);
        }

        @ParameterizedTest
        @ValueSource(strings = {"", " "})
        void testCreateNameIsEmpty(String name) {
            assertThatThrownBy(() -> {
                Product.create(name, Money.of(3000), 1000);
            }).isInstanceOf(InvalidProductException.class);
        }

        @Test 
        @DisplayName("测试名称边界，长度为101，报错")
        void testCreateNameLargeChars() {
            String name = "a".repeat(101);
            assertThatThrownBy(() -> {
                Product.create(name, Money.of(3000), 1000);
            }).isInstanceOf(InvalidProductException.class);
        }

        @Test 
        @DisplayName("测试名称边界，长度为100")
        void testCreateNameLengthIsOk() {
            String name = "a".repeat(100);
            assertThatCode(() -> {
                Product.create(name, Money.of(3000), 1000);
            }).doesNotThrowAnyException();
        }

        @Test 
        @DisplayName("测试传入一个空的价格")
        void testCreatePriceIsNull() {
            assertThatThrownBy(() -> {
                Product.create("xiaomi", null, 1000);
            }).isInstanceOf(InvalidProductException.class);
        }

        @ParameterizedTest 
        @DisplayName("测试价格传入负值或者0")
        @ValueSource(strings = {"0", "-1.00"})
        void testCreatePriceIsNagetive(String price) {
            assertThatThrownBy(() -> {
                Product.create("xiaomi", Money.of(price), 1000);
            }).isInstanceOf(InvalidProductException.class);
        }

        @ParameterizedTest 
        @DisplayName("测试传入不合法的库存")
        @ValueSource(ints = {-1, 1000000})
        void testCreateStockIsInvalid(int stock) {
            assertThatThrownBy(() -> {
                Product.create("xiaomi", Money.of("2000"), stock);
            }).isInstanceOf(InvalidProductException.class);
        }

        @ParameterizedTest 
        @DisplayName("测试传入边界库存")
        @ValueSource(ints = {0, 999999})
        void testCreateStockIsOk(int stock) {
            assertThatCode(() -> {
                Product.create("xiaomi", Money.of("2000"), stock);
            }).doesNotThrowAnyException();
        }
    }

    @Nested class ChangePrice {
        @Test 
        @DisplayName("测试正常修改价格")
        void testChangePriceNormal() {
            Money origin = Money.of(2000);
            Product pro = Product.create("xiaomi", origin, 10);
            pro.changePrice(Money.of(3000));                     
            assertThat(pro.price()).isEqualTo(Money.of(3000));  
            assertThat(pro.price()).isNotEqualTo(origin);
        }

        @Test 
        @DisplayName("测试修改价格为空")
        void testChangeMoneyNull() {
            Product pro = Product.create("xiaomi", Money.of(2000), 10);
            assertThatThrownBy(() -> {
                pro.changePrice(null);
            }).isInstanceOf(InvalidProductException.class);
            assertThat(pro.price()).isEqualTo(Money.of(2000));
        }

        @Test 
        @DisplayName("测试修改价格为小于1")
        void testChangeMoneyNegitave() {
            Product pro = Product.create("xiaomi", Money.of(2000), 10);
            assertThatThrownBy(() -> {
                pro.changePrice(Money.of("-1.00"));
            }).isInstanceOf(InvalidProductException.class);
            assertThat(pro.price()).isEqualTo(Money.of(2000));
        }
    }

    /**
     * 分组测试，专门测试库存扣减
     * Deduct
     */
    @Nested class Deduct { 

        @Test 
        @DisplayName("测试正常扣减库存")
        void testNormalDeductStock() {
            Product product = Product.create("xiaomi", Money.of(2000), 10);
            product.deduct(2);
            assertThat(product.stock()).isEqualTo(8);
        }

        @Test 
        @DisplayName("测试扣减库存到0")
        void testDeductStockToZero() {
            Product product = Product.create("xiaomi", Money.of(2000), 10);
            assertThatCode(() -> {
                product.deduct(10);
            }).doesNotThrowAnyException();
            assertThat(product.stock()).isEqualTo(0);
        }

        @ParameterizedTest 
        @ValueSource(ints = {0, 100})
        @DisplayName("测试扣减无效库存")
        void testDeductInvalidStock(int stock) {
            Product product = Product.create("xiaomi", Money.of(2000), 10);
            assertThatThrownBy(() -> {
                product.deduct(stock);
            }).isInstanceOf(InvalidQuantityException.class);
            assertThat(product.stock()).isEqualTo(10);
        }

        @Test 
        @DisplayName("测试扣减已下架的商品")
        void testDeductShelfProduct() {
            Product product = Product.create("xiaomi", Money.of(2000), 10);
            product.changeStatus(ProductStatus.OFF_SHELF);
            assertThatThrownBy(() -> {
                product.deduct(2);
            }).isInstanceOf(ProductOffShelfException.class);
        }

        @Test 
        @DisplayName("测试已下架 + 库存不足")
        void testDeductShelfAndNotEnouthProduct() {
            Product product = Product.create("xiaomi", Money.of(2000), 10);
            product.changeStatus(ProductStatus.OFF_SHELF);
            assertThatThrownBy(() -> {
                product.deduct(12);
            }).isInstanceOf(ProductOffShelfException.class);
        }


        @Test 
        @DisplayName("失败后状态不变")
        void testDeductFailedAndStatusIsOk() {
            Product product = Product.create("xiaomi", Money.of(2000), 10);
            assertThatThrownBy(() -> {
                product.deduct(12);
            }).isInstanceOf(InsufficientStockException.class);
            assertThat(product.stock()).isEqualTo(10);
        }

        
     }
    @Nested class Restore { 

        @ParameterizedTest 
        @ValueSource(ints = {0, 100})
        @DisplayName("测试增加库存超过基线范围")
        void testRestoreInvalidStock(int stock) {
            Product product = Product.create("xiaomi", Money.of(2000), 10);
            assertThatThrownBy(() -> {
                product.restore(stock);
            }).isInstanceOf(InvalidQuantityException.class);
            assertThat(product.stock()).isEqualTo(10);
        }

        @Test 
        @DisplayName("测试增加库存后数量超过最大值")
        void testRestorLargeThanMaxStore() {
            Product product = Product.create("xiaomi", Money.of(2000), 999998);
            assertThatThrownBy(() -> {
                product.restore(2);
            }).isInstanceOf(InvalidQuantityException.class);
            assertThat(product.stock()).isEqualTo(999998);
        }

        @Test 
        @DisplayName("测试正常增加库存")
        void testRestorNormal() {
            Product product = Product.create("xiaomi", Money.of(2000), 10);
            product.restore(2);
            assertThat(product.stock()).isEqualTo(12);
        }
     }

    /**
     * 专门测试修改状态
     * ChangeStatus
     */
    @Nested class ChangeStatus { 

        @Test 
        @DisplayName("测试正常修改状态")
        void testNormalChangeStatus() {
            Product product = Product.create("xiaomi", Money.of(2000), 10);
            product.changeStatus(ProductStatus.OFF_SHELF);
            assertThat(product.status()).isEqualTo(ProductStatus.OFF_SHELF);
        }

        @Test 
        @DisplayName("测试同状态修改")
        void testUpdateSameStatus() {
            Product pro = Product.create("xiaomi", Money.of(2000), 10);
            assertThatCode(() -> {
                pro.changeStatus(ProductStatus.ON_SALE);
            }).doesNotThrowAnyException();
            assertThat(pro.status()).isEqualTo(ProductStatus.ON_SALE);
        }

        @Test 
        @DisplayName("测试传入null")
        void testUpdateStatusNull() {
            Product pro = Product.create("xiaomi", Money.of(2000), 10);
            assertThatThrownBy(() -> {
                pro.changeStatus(null);
            }).isInstanceOf(InvalidProductException.class);
        }
     }

    @Nested class AssignId {
        @Test 
        @DisplayName("测试分配ID")
        void testAssignId() {
            Product pro = Product.create("xiaomi", Money.of(1000), 10);
            pro.assignId(7);
            assertThat(pro.id()).isEqualTo(new ProductId(7));
        }

        @Test 
        @DisplayName("测试重复分配ID")
        void testAssignIdAgain() {
            Product pro = Product.create("xiaomi", Money.of(4000), 10);
            pro.assignId(7);
            assertThatThrownBy(() -> {
                pro.assignId(8);
            }).isInstanceOf(IllegalStateException.class);
            assertThat(pro.id()).isEqualTo(new ProductId(7));
        }

     }

}
