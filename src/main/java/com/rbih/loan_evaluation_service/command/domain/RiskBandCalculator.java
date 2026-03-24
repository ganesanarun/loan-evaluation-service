package com.rbih.loan_evaluation_service.command.domain;

import org.springframework.stereotype.Component;

@Component
public class RiskBandCalculator {

	public RiskBand of(Integer creditScore) {
		// Illegal values won't come to service class; however, java compiler expects this
		// to be an exhaustive list.
		return switch (creditScore) {
			case Integer score when score >= 750 -> RiskBand.LOW;
			case Integer score when score >= 650 -> RiskBand.MEDIUM;
			case Integer score when score >= 600 -> RiskBand.HIGH;
			default -> throw new IllegalArgumentException("Unsupported creditScore: " + creditScore);
		};
	}

}
