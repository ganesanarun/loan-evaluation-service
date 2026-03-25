package com.rbih.loan_evaluation_service.command.domain;

import java.math.BigDecimal;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MoneyAttributeConverter implements AttributeConverter<Money, BigDecimal> {

	@Override
	public BigDecimal convertToDatabaseColumn(Money money) {
		return money == null ? null : money.amount();
	}

	@Override
	public Money convertToEntityAttribute(BigDecimal amount) {
		return amount == null ? null : Money.of(amount);
	}

}
