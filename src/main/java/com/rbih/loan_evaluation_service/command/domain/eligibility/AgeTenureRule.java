package com.rbih.loan_evaluation_service.command.domain.eligibility;

import java.util.Optional;

import com.rbih.loan_evaluation_service.command.domain.EmiPayables;
import com.rbih.loan_evaluation_service.command.domain.LoanApplication;
import com.rbih.loan_evaluation_service.command.domain.RejectionReason;
import lombok.AllArgsConstructor;

import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.AGE_TENURE_LIMIT_EXCEEDED;

@AllArgsConstructor
public class AgeTenureRule implements EligibilityRule {

	private final int yearsThreshold;

	@Override
	public Optional<RejectionReason> evaluate(LoanApplication application, EmiPayables emiPayables) {
		int tenureYears = application.loan().tenureMonths() / 12;
		return (application.applicant().age() + tenureYears) > yearsThreshold ? Optional.of(AGE_TENURE_LIMIT_EXCEEDED)
				: Optional.empty();
	}

}
