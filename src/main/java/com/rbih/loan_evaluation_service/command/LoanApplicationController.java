package com.rbih.loan_evaluation_service.command;

import com.rbih.loan_evaluation_service.command.api.LoanApplicationApi;
import com.rbih.loan_evaluation_service.command.model.LoanApplicationDraft;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoanApplicationController implements LoanApplicationApi {

	@Override
	public ResponseEntity<?> evaluateLoan(LoanApplicationDraft loanApplicationDraft) {
		return LoanApplicationApi.super.evaluateLoan(loanApplicationDraft);
	}

}
