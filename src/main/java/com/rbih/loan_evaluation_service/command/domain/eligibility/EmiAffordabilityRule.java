package com.rbih.loan_evaluation_service.command.domain.eligibility;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import com.rbih.loan_evaluation_service.command.domain.EmiPayables;
import com.rbih.loan_evaluation_service.command.domain.LoanApplication;
import com.rbih.loan_evaluation_service.command.domain.RejectionReason;

import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.EMI_EXCEEDS_60_PERCENT;

public class EmiAffordabilityRule implements EligibilityRule {

	private final BigDecimal threshold;

	public EmiAffordabilityRule(BigDecimal percentage) {
		this.threshold = percentage.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
	}

	@Override
	public Optional<RejectionReason> evaluate(LoanApplication application, EmiPayables emiPayables) {
		return emiPayables.emi().isGreaterThan(application.applicant().monthlyIncome().multiply(threshold))
				? Optional.of(EMI_EXCEEDS_60_PERCENT) : Optional.empty();
	}

}
