package com.rbih.loan_evaluation_service.command.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.rbih.loan_evaluation_service.command.domain.calculator.InterestCalculator;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.AGE_TENURE_LIMIT_EXCEEDED;
import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.EMI_EXCEEDS_60_PERCENT;
import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.LOW_CREDIT_SCORE;

@Service
@AllArgsConstructor
public class LoanApplicationService {

	private final EmiCalculator emiCalculator;

	private final RiskBandCalculator riskBandCalculator;

	private final InterestCalculator interestCalculator;

	public LoanApplicationResult evaluateThis(LoanApplication application) {
		var preemptiveRejectionReasons = preemptiveEligibility(application);
		if (!preemptiveRejectionReasons.isEmpty()) {
			return new LoanApplicationResult.Rejected(UUID.randomUUID(), preemptiveRejectionReasons);
		}
		var interestRate = interestCalculator.calculateFor(application);
		var emiPayables = emiCalculator.calculate(application.loan().amount(), application.loan().tenureMonths(),
				interestRate);
		final var reasons = checkEligibility(application, emiPayables);
		if (!reasons.isEmpty()) {
			return new LoanApplicationResult.Rejected(UUID.randomUUID(), reasons);
		}
		var riskBand = riskBandCalculator.of(application.applicant().creditScore());
		return new LoanApplicationResult.Approved(UUID.randomUUID(), riskBand, new Offer(interestRate,
				application.loan().tenureMonths(), emiPayables.emi(), emiPayables.totalPayable()));
	}

	private List<RejectionReason> preemptiveEligibility(LoanApplication application) {
		final var lowCreditScore = isLowCreditScore(application);
		return lowCreditScore ? List.of(LOW_CREDIT_SCORE) : List.of();
	}

	private List<RejectionReason> checkEligibility(LoanApplication application, EmiPayables emiPayables) {
		final var loanTenureAgeExceedingLimit = isLoanTenureAgeExceedingLimit(application);
		final var emiGreaterThanPercentageOfSalaryLimit = isEmiGreaterThanPercentageOfSalaryLimit(application,
				emiPayables);
		var reasons = new ArrayList<RejectionReason>();
		if (loanTenureAgeExceedingLimit) {
			reasons.add(AGE_TENURE_LIMIT_EXCEEDED);
		}
		if (emiGreaterThanPercentageOfSalaryLimit) {
			reasons.add(EMI_EXCEEDS_60_PERCENT);
		}
		return reasons;
	}

	private boolean isEmiGreaterThanPercentageOfSalaryLimit(LoanApplication application, EmiPayables emiPayables) {
		return emiPayables.emi()
			.compareTo(application.applicant().monthlyIncome().multiply(BigDecimal.valueOf(0.6))) > 0;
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
