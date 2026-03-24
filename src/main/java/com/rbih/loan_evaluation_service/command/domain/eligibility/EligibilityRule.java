package com.rbih.loan_evaluation_service.command.domain.eligibility;

import java.util.Optional;

import com.rbih.loan_evaluation_service.command.domain.EmiPayables;
import com.rbih.loan_evaluation_service.command.domain.LoanApplication;
import com.rbih.loan_evaluation_service.command.domain.RejectionReason;

public interface EligibilityRule {

	Optional<RejectionReason> evaluate(LoanApplication application, EmiPayables emiPayables);

}
