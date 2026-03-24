package com.rbih.loan_evaluation_service.command.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.AGE_TENURE_LIMIT_EXCEEDED;
import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.EMI_EXCEEDS_60_PERCENT;
import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.LOW_CREDIT_SCORE;

@Service
@AllArgsConstructor
public class LoanApplicationService {

	private final EmiCalculator emiCalculator;

	public LoanApplicationResult evaluateThis(LoanApplication application) {
		if (isLowCreditScore(application)) {
			return new LoanApplicationResult.Rejected(UUID.randomUUID(), List.of(LOW_CREDIT_SCORE));
		}
		if (isLoanTenureAgeExceedingLimit(application)) {
			return new LoanApplicationResult.Rejected(UUID.randomUUID(), List.of(AGE_TENURE_LIMIT_EXCEEDED));
		}
		var interestRate = getInterestRate(application);
		var emiPayables = emiCalculator.calculate(application.loan().amount(), application.loan().tenureMonths(),
				interestRate);
		if (isEmiGreaterThanPercentageOfSalaryLimit(application, emiPayables)) {
			return new LoanApplicationResult.Rejected(UUID.randomUUID(), List.of(EMI_EXCEEDS_60_PERCENT));
		}
		var riskBand = getRiskBandOf(application.applicant().creditScore());
		return new LoanApplicationResult.Approved(UUID.randomUUID(), riskBand, new Offer(interestRate,
				application.loan().tenureMonths(), emiPayables.emi(), emiPayables.totalPayable()));
	}

	private boolean isEmiGreaterThanPercentageOfSalaryLimit(LoanApplication application, EmiPayables emiPayables) {
		return emiPayables.emi()
			.compareTo(application.applicant().monthlyIncome().multiply(BigDecimal.valueOf(0.6))) > 0;
	}

	private RiskBand getRiskBandOf(Integer creditScore) {
		// Illegal values won't come to service class; however, java compiler expects this
		// to be an exhaustive list.
		return switch (creditScore) {
			case Integer score when score >= 750 -> RiskBand.LOW;
			case Integer score when score >= 650 -> RiskBand.MEDIUM;
			case Integer score when score >= 600 -> RiskBand.HIGH;
			default -> throw new IllegalArgumentException("Unsupported creditScore: " + creditScore);
		};
	}

	private BigDecimal getInterestRate(LoanApplication application) {
		var riskPremiumInterestRate = getRiskPremiumInterestRate(application);
		var employmentPremiumInterestRate = getEmploymentPremiumInterestRate(application);
		var loanSizePremiumInterestRate = getLoanSizePremiumInterestRate(application);
		return getBaseInterestRate().add(riskPremiumInterestRate)
			.add(employmentPremiumInterestRate)
			.add(loanSizePremiumInterestRate);
	}

	private BigDecimal getLoanSizePremiumInterestRate(LoanApplication application) {
		return application.loan().amount().compareTo(BigDecimal.valueOf(10_00_000)) > 0 ? new BigDecimal("0.5")
				: new BigDecimal("0.0");
	}

	private BigDecimal getEmploymentPremiumInterestRate(LoanApplication application) {
		return switch (application.applicant().employmentType()) {
			case SALARIED -> new BigDecimal("0.0");
			case SELF_EMPLOYED -> new BigDecimal("1.0");
		};
	}

	private BigDecimal getRiskPremiumInterestRate(LoanApplication application) {
		var riskBand = getRiskBandOf(application.applicant().creditScore());
		return switch (riskBand) {
			case LOW -> new BigDecimal("0.0");
			case MEDIUM -> new BigDecimal("1.5");
			case HIGH -> new BigDecimal("3.0");
		};
	}

	private BigDecimal getBaseInterestRate() {
		return new BigDecimal("12.00");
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
