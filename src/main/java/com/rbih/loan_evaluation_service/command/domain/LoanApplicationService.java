package com.rbih.loan_evaluation_service.command.domain;

import java.util.function.Function;

import com.rbih.loan_evaluation_service.command.domain.calculator.InterestCalculator;
import com.rbih.loan_evaluation_service.command.domain.eligibility.LoanEligibilityEngine;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static com.rbih.loan_evaluation_service.command.domain.ApplicationStatus.REJECTED;
import static java.time.ZonedDateTime.now;

@AllArgsConstructor
@Slf4j
public class LoanApplicationService {

	private final EmiCalculator emiCalculator;

	private final RiskBandCalculator riskBandCalculator;

	private final InterestCalculator interestCalculator;

	private final LoanEligibilityEngine loanEligibilityEngine;

	private final Function<LoanApplicationEntity, LoanApplicationEntity> saveLoanApplication;

	@Transactional
	public LoanApplicationResult evaluateThis(LoanApplication application) {
		var preemptiveRejectionReasons = loanEligibilityEngine.check(application);
		var entity = application.toEntity();
		if (!preemptiveRejectionReasons.isEmpty()) {
			log.error("application {} has been rejected preemptively with following reasons {}", application,
					preemptiveRejectionReasons);
			var savedEntity = saveLoanApplication.apply(entity.toBuilder().status(REJECTED).createdAt(now()).build());
			return new LoanApplicationResult.Rejected(savedEntity.getId(), preemptiveRejectionReasons);
		}
		var interestRate = interestCalculator.calculateFor(application);
		var emiPayables = emiCalculator.calculate(application.loan().amount(), application.loan().tenureMonths(),
				interestRate);
		final var reasons = loanEligibilityEngine.check(application, emiPayables);
		if (!reasons.isEmpty()) {
			log.error("application {} has been rejected with following reasons {}", application, reasons);
			var savedEntity = saveLoanApplication.apply(entity.toBuilder().status(REJECTED).createdAt(now()).build());
			return new LoanApplicationResult.Rejected(savedEntity.getId(), reasons);
		}
		var riskBand = riskBandCalculator.of(application.applicant().creditScore());
		var savedEntity = saveLoanApplication
			.apply(entity.toBuilder().status(ApplicationStatus.APPROVED).createdAt(now()).build());
		log.info("application {} is approved", application);
		return new LoanApplicationResult.Approved(savedEntity.getId(), riskBand, new Offer(interestRate,
				application.loan().tenureMonths(), emiPayables.emi(), emiPayables.totalPayable()));
	}

}
