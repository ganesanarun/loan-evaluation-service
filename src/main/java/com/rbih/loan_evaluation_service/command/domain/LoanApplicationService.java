package com.rbih.loan_evaluation_service.command.domain;

import java.util.UUID;

import com.rbih.loan_evaluation_service.command.domain.calculator.InterestCalculator;
import com.rbih.loan_evaluation_service.command.domain.eligibility.LoanEligibilityEngine;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LoanApplicationService {

	private final EmiCalculator emiCalculator;

	private final RiskBandCalculator riskBandCalculator;

	private final InterestCalculator interestCalculator;

	private final LoanEligibilityEngine loanEligibilityEngine;

	public LoanApplicationResult evaluateThis(LoanApplication application) {
		var preemptiveRejectionReasons = loanEligibilityEngine.check(application);
		if (!preemptiveRejectionReasons.isEmpty()) {
			return new LoanApplicationResult.Rejected(UUID.randomUUID(), preemptiveRejectionReasons);
		}
		var interestRate = interestCalculator.calculateFor(application);
		var emiPayables = emiCalculator.calculate(application.loan().amount(), application.loan().tenureMonths(),
				interestRate);
		final var reasons = loanEligibilityEngine.check(application, emiPayables);
		if (!reasons.isEmpty()) {
			return new LoanApplicationResult.Rejected(UUID.randomUUID(), reasons);
		}
		var riskBand = riskBandCalculator.of(application.applicant().creditScore());
		return new LoanApplicationResult.Approved(UUID.randomUUID(), riskBand, new Offer(interestRate,
				application.loan().tenureMonths(), emiPayables.emi(), emiPayables.totalPayable()));
	}

}
