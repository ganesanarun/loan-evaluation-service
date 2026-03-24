package com.rbih.loan_evaluation_service.command.domain.calculator;

import java.math.BigDecimal;

import com.rbih.loan_evaluation_service.command.domain.LoanApplication;
import com.rbih.loan_evaluation_service.command.domain.RiskBandCalculator;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class RiskBandPremiumContributor implements InterestPremiumCalculator {

	private final RiskBandCalculator riskBandCalculator;

	@Override
	public BigDecimal calculateFor(LoanApplication application) {
		var riskBand = riskBandCalculator.of(application.applicant().creditScore());
		return switch (riskBand) {
			case LOW -> new BigDecimal("0.0");
			case MEDIUM -> new BigDecimal("1.5");
			case HIGH -> new BigDecimal("3.0");
		};
	}

}
