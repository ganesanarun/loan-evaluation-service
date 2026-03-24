package com.rbih.loan_evaluation_service.command.domain;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.LOW_CREDIT_SCORE;

@Service
public class LoanApplicationService {

	public LoanApplicationResult evaluateThis(LoanApplication application) {
		if (isLowCreditScore(application)) {
			return new LoanApplicationResult.Rejected(UUID.randomUUID(), List.of(LOW_CREDIT_SCORE));
		}
		if (isLoanTenureAgeExceedingLimit(application)) {
			return new LoanApplicationResult.Rejected(UUID.randomUUID(),
					List.of(RejectionReason.AGE_TENURE_LIMIT_EXCEEDED));
		}
		return null;
	}

	private boolean isLowCreditScore(LoanApplication application) {
		return application.applicant().creditScore() < 600;
	}

	private boolean isLoanTenureAgeExceedingLimit(LoanApplication application) {
		var ageOfApplicantInYears = application.applicant().age();
		var tenureInYears = application.loan().tenureMonths() / 12;
		return ageOfApplicantInYears + tenureInYears > 65;
	}

}
