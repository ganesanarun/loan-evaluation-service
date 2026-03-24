package com.rbih.loan_evaluation_service.command.domain.calculator;

import java.math.BigDecimal;

import com.rbih.loan_evaluation_service.command.domain.LoanApplication;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class BaseInterestRateCalculator implements InterestCalculator {

	private final BigDecimal rate;

	@Override
	public BigDecimal calculateFor(LoanApplication application) {
		return rate;
	}

}
