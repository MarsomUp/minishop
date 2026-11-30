package com.minishop.product.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.minishop.product.domain.exception.InvalidMoneyException;

public record Money(BigDecimal amount) {

    private static final Integer SCALE = 2;

    public Money {
        if (amount == null) {
            throw new NullPointerException("amount not be null");
        }
        if (amount.scale() > 2) {
            throw new InvalidMoneyException("amount scale can not large two");
        }
        amount.setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static Money of(String amount) {
        return new Money(new BigDecimal(amount));
    }

    public static Money of(Long yuan) {
        return new Money(new BigDecimal(yuan));
    }

    public Money add(Money money) {
        return new Money(this.amount().add(money.amount()));
    }

    public Money multiply(int factor) {
        return new Money(this.amount.multiply(new BigDecimal(factor)));
    }

    public boolean isPositive() {
        return this.amount.signum() > 0;
    }

    public boolean isNegative() {
        return this.amount.signum() < 0;
    }

    public boolean isZero() {
        return this.amount.signum() == 0;
    }

    public String asPlainString() {
        return this.amount.toPlainString();
    }
}
