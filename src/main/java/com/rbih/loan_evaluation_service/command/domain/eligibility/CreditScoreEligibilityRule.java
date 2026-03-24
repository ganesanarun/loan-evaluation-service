package com.rbih.loan_evaluation_service.command.domain.eligibility;

import java.util.Optional;

import com.rbih.loan_evaluation_service.command.domain.LoanApplication;
import com.rbih.loan_evaluation_service.command.domain.RejectionReason;
import lombok.AllArgsConstructor;

import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.LOW_CREDIT_SCORE;

@AllArgsConstructor
public class CreditScoreEligibilityRule implements PreemptiveEligibilityRule {

	private final int minimumCreditScore;

	@Override
	public Optional<RejectionReason> evaluate(LoanApplication application) {
		return application.applicant().creditScore() < minimumCreditScore ? Optional.of(LOW_CREDIT_SCORE)
				: Optional.empty();
	}

}
