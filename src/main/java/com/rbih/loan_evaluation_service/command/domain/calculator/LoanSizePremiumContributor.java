package com.rbih.loan_evaluation_service.command.domain.calculator;

import java.math.BigDecimal;

import com.rbih.loan_evaluation_service.command.domain.LoanApplication;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class LoanSizePremiumContributor implements InterestPremiumCalculator {

	private final BigDecimal upperBound;

	@Override
	public BigDecimal calculateFor(LoanApplication application) {
		return application.loan().amount().compareTo(upperBound) > 0 ? new BigDecimal("0.5") : BigDecimal.ZERO;
	}

}
