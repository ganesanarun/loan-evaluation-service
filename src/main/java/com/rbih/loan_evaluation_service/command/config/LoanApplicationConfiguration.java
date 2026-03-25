package com.rbih.loan_evaluation_service.command.config;

import java.math.BigDecimal;
import java.util.List;

import com.rbih.loan_evaluation_service.command.domain.EmiCalculator;
import com.rbih.loan_evaluation_service.command.domain.LoanApplicationService;
import com.rbih.loan_evaluation_service.command.domain.Money;
import com.rbih.loan_evaluation_service.command.domain.RiskBandCalculator;
import com.rbih.loan_evaluation_service.command.domain.calculator.AccumulativeRateCalculator;
import com.rbih.loan_evaluation_service.command.domain.calculator.BaseInterestRateCalculator;
import com.rbih.loan_evaluation_service.command.domain.calculator.EmploymentTypePremiumContributor;
import com.rbih.loan_evaluation_service.command.domain.calculator.InterestCalculator;
import com.rbih.loan_evaluation_service.command.domain.calculator.InterestPremiumCalculator;
import com.rbih.loan_evaluation_service.command.domain.calculator.LoanSizePremiumContributor;
import com.rbih.loan_evaluation_service.command.domain.calculator.RiskBandPremiumContributor;
import com.rbih.loan_evaluation_service.command.domain.eligibility.AgeTenureRule;
import com.rbih.loan_evaluation_service.command.domain.eligibility.CreditScoreEligibilityRule;
import com.rbih.loan_evaluation_service.command.domain.eligibility.EligibilityRule;
import com.rbih.loan_evaluation_service.command.domain.eligibility.EmiAffordabilityRule;
import com.rbih.loan_evaluation_service.command.domain.eligibility.LoanEligibilityEngine;
import com.rbih.loan_evaluation_service.command.domain.eligibility.PreemptiveEligibilityRule;
import com.rbih.loan_evaluation_service.command.repository.LoanApplicationRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoanApplicationConfiguration {

	@Bean
	public BaseInterestRateCalculator baseInterestCalculator() {
		return new BaseInterestRateCalculator(new BigDecimal("12.0"));
	}

	@Bean
	public InterestPremiumCalculator riskBandPremiumContributor(RiskBandCalculator riskBandCalculator) {
		return new RiskBandPremiumContributor(riskBandCalculator);
	}

	@Bean
	public InterestPremiumCalculator loanSizePremiumContributor() {
		return new LoanSizePremiumContributor(Money.of(BigDecimal.valueOf(10_00_000)));
	}

	@Bean
	public InterestPremiumCalculator employmentPremiumContributor() {
		return new EmploymentTypePremiumContributor();
	}

	@Bean
	public InterestCalculator interestCalculator(BaseInterestRateCalculator baseInterestCalculator,
			List<InterestPremiumCalculator> premiumContributors) {
		return new AccumulativeRateCalculator(baseInterestCalculator, premiumContributors);
	}

	@Bean
	public PreemptiveEligibilityRule creditScoreEligibilityRule() {
		return new CreditScoreEligibilityRule(600);
	}

	@Bean
	public EligibilityRule affordableEligibilityRule() {
		return new EmiAffordabilityRule(BigDecimal.valueOf(60));
	}

	@Bean
	public EligibilityRule AgeTenureEligibilityRule() {
		return new AgeTenureRule(65);
	}

	@Bean
	public LoanApplicationService loanApplicationService(EmiCalculator emiCalculator,
			LoanEligibilityEngine loanEligibilityEngine, RiskBandCalculator riskBandCalculator,
			InterestCalculator interestCalculator, LoanApplicationRepository loanApplicationRepository) {
		return new LoanApplicationService(emiCalculator, riskBandCalculator, interestCalculator, loanEligibilityEngine,
				loanApplicationRepository::save);
	}

}
