package com.rbih.loan_evaluation_service.command.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount) {

	private static final int SCALE = 2;

	private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

	public Money {
		Objects.requireNonNull(amount, "amount must not be null");
		amount = amount.setScale(SCALE, ROUNDING);
	}

	public static Money of(BigDecimal amount) {
		return new Money(amount);
	}

	public static Money of(String amount) {
		return new Money(new BigDecimal(amount));
	}

	public Money multiply(int factor) {
		return new Money(amount.multiply(BigDecimal.valueOf(factor)));
	}

	public Money multiply(BigDecimal factor) {
		return new Money(amount.multiply(factor));
	}

	public boolean isGreaterThan(Money other) {
		return amount.compareTo(other.amount) > 0;
	}

}
