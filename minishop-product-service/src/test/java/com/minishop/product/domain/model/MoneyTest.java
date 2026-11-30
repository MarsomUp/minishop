package com.minishop.product.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.minishop.product.domain.exception.InvalidMoneyException;

public class MoneyTest {

    @Test 
    @DisplayName("测试输入一个整形金额，看他最终的小数位是不是2位")
    void testAmountScale() {
        assertThat(Money.of(100).amount().scale()).isEqualTo(2);
    }

    @Test 
    @DisplayName("测试输入一个字符串整形数字，看最终的PlainString是否为包含2为小数的字符串")
    void testPlainString() {
        assertThat(Money.of("100").asPlainString()).isEqualTo("100.00");
    }

    @Test 
    @DisplayName("测试输入一个Long数，看最终的PlainString是否为包含2为小数的字符串")
    void testPlainStringLong() {
        assertThat(Money.of(100L).asPlainString()).isEqualTo("100.00");
    }

    @Test 
    @DisplayName("测试1.0和1.00是否相等")
    void testTwoMoneyObjectsAreEqual() {
        assertThat(Money.of("1.0")).isEqualTo(Money.of("1.00"));
    }

    @Test 
    @DisplayName("测试输入不合法的金额")
    void testInputInvalidMoney() {
        assertThatThrownBy(() -> {
            Money.of("0.001");
        }).isInstanceOf(InvalidMoneyException.class);
    }

    @Test 
    @DisplayName("测试输入不合法金额2")
    void testInputInvalidMoney2() {
        assertThatThrownBy(() -> {
            Money.of("1.005");
        }).isInstanceOf(InvalidMoneyException.class);
    }

    @Test 
    @DisplayName("测试输入空值")
    void testInputNull() {
        assertThatThrownBy(() -> {
            Money.of((String) null);  // 明确是哪个重载，避免以后有人加 of(Integer) 时变歧义
        }).isInstanceOf(NullPointerException.class);
    }

    @Test 
    @DisplayName("测试金额加法精度")
    void testAddMoney() {
        assertThat(Money.of("0.10").add(Money.of("0.20")).asPlainString())
        .isEqualTo("0.30");
    }

    @Test 
    @DisplayName("测试金额乘法")
    void testMultiplyMoney() {
        assertThat(Money.of("99.00").multiply(3).asPlainString()
        ).isEqualTo("297.00");
    }

    @Test 
    @DisplayName("测试金额能否为负值")
    void testMoneyNegative() {
        assertThat(Money.of("-1.00").isNegative()).isTrue();
    }

    @Test 
    @DisplayName("测试金额能否为0")
    void testMoneyIsZero() {
        assertThat(Money.of("0").isZero()).isTrue();
    }

    @Test
    @DisplayName("非数字字符串抛 InvalidMoneyException")
    void testInvalidNumberString() {
        assertThatThrownBy(() -> Money.of("abc"))
            .isInstanceOf(InvalidMoneyException.class);
    }

}
