package com.rbih.loan_evaluation_service.command.domain.calculator;

import java.math.BigDecimal;

import com.rbih.loan_evaluation_service.command.domain.LoanApplication;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class EmploymentTypePremiumContributor implements InterestPremiumCalculator {

	@Override
	public BigDecimal calculateFor(LoanApplication application) {
		return switch (application.applicant().employmentType()) {
			case SALARIED -> BigDecimal.ZERO;
			case SELF_EMPLOYED -> BigDecimal.ONE;
		};
	}

}
