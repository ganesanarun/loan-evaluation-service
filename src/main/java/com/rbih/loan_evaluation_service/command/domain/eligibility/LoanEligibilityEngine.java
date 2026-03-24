package com.rbih.loan_evaluation_service.command.domain.eligibility;

import java.util.List;
import java.util.Optional;

import com.rbih.loan_evaluation_service.command.domain.LoanApplication;
import com.rbih.loan_evaluation_service.command.domain.RejectionReason;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class LoanEligibilityEngine {

	private final List<PreemptiveEligibilityRule> preemptiveEligibilityRules;

	public List<RejectionReason> check(LoanApplication application) {
		return preemptiveEligibilityRules.stream()
			.map(rule -> rule.evaluate(application))
			.filter(Optional::isPresent)
			.map(Optional::get)
			.toList();
	}

}
