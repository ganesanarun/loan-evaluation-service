package com.rbih.loan_evaluation_service.command.domain.calculator;

import java.math.BigDecimal;

import com.rbih.loan_evaluation_service.command.domain.LoanApplication;

public interface InterestCalculator {

	BigDecimal calculateFor(LoanApplication application);

}
