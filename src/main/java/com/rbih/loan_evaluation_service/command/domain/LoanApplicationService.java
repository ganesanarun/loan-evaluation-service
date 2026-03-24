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
		return null;
	}

	private boolean isLowCreditScore(LoanApplication application) {
		return application.applicant().creditScore() < 600;
	}

}
