package com.rbih.loan_evaluation_service.command.domain.calculator;

import java.math.BigDecimal;
import java.util.List;

import com.rbih.loan_evaluation_service.command.domain.LoanApplication;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class AccumulativeRateCalculator implements InterestCalculator {

	private final BaseInterestRateCalculator baseRateCalculator;

	private final List<InterestPremiumCalculator> premiumRateCalculators;

	@Override
	public BigDecimal calculateFor(LoanApplication application) {
		return premiumRateCalculators.stream()
			.map(c -> c.calculateFor(application))
			.reduce(baseRateCalculator.calculateFor(application), BigDecimal::add);
	}

}
