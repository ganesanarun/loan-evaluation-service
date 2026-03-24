package com.rbih.loan_evaluation_service.command.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.AGE_TENURE_LIMIT_EXCEEDED;
import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.EMI_EXCEEDS_60_PERCENT;
import static com.rbih.loan_evaluation_service.command.domain.RejectionReason.LOW_CREDIT_SCORE;

@Service
public class LoanApplicationService {

	private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);

	private static final int MONEY_SCALE = 2;

	public LoanApplicationResult evaluateThis(LoanApplication application) {
		if (isLowCreditScore(application)) {
			return new LoanApplicationResult.Rejected(UUID.randomUUID(), List.of(LOW_CREDIT_SCORE));
		}
		if (isLoanTenureAgeExceedingLimit(application)) {
			return new LoanApplicationResult.Rejected(UUID.randomUUID(), List.of(AGE_TENURE_LIMIT_EXCEEDED));
		}
		var interestRate = getInterestRate(application);
		var emiPayables = getEMIForThis(application, interestRate);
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

	/*
	 * EMI = P * r * (1+r)^n / ((1+r)^n - 1)
	 */
	private EmiPayables getEMIForThis(LoanApplication application, BigDecimal interestRate) {
		final var monthlyRateDivisor = BigDecimal.valueOf(1200);
		var principal = application.loan().amount();
		int tenureMonths = application.loan().tenureMonths();
		var monthlyRate = interestRate.divide(monthlyRateDivisor, MC);
		var onePlusRPowerN = BigDecimal.ONE.add(monthlyRate).pow(tenureMonths, MC);
		var numerator = principal.multiply(monthlyRate, MC).multiply(onePlusRPowerN, MC);
		var denominator = onePlusRPowerN.subtract(BigDecimal.ONE);
		var emi = numerator.divide(denominator, MONEY_SCALE, RoundingMode.HALF_UP);
		var totalPayable = emi.multiply(BigDecimal.valueOf(tenureMonths)).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
		return new EmiPayables(emi, totalPayable);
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
