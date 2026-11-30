package com.minishop.product.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import com.minishop.product.domain.exception.InvalidMoneyException;

public record Money(BigDecimal amount) {

    private static final int SCALE = 2;

    public Money {
        if (amount == null) {
            throw new NullPointerException("Amount cannot be empty");
        }
        if (amount.scale() > SCALE) {
            throw new InvalidMoneyException("The amount cannot have more than 2 decimal places.");
        }
        amount = amount.setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static Money of(String amount) {
        try {
            return new Money(new BigDecimal(amount));
        } catch(NumberFormatException e) {
            throw new InvalidMoneyException("The amount is invalid");
        }
        
    }

    public static Money of(long yuan) {
        return new Money(BigDecimal.valueOf(yuan));
    }

    public Money add(Money money) {
        Objects.requireNonNull(money);
        return new Money(this.amount().add(money.amount()));
    }

    public Money multiply(int factor) {
        return new Money(this.amount.multiply(BigDecimal.valueOf(factor)));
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
