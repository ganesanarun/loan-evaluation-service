package com.rbih.loan_evaluation_service.command;

import com.rbih.loan_evaluation_service.command.api.LoanApplicationApi;
import com.rbih.loan_evaluation_service.command.domain.LoanApplicationResult;
import com.rbih.loan_evaluation_service.command.domain.LoanApplicationService;
import com.rbih.loan_evaluation_service.command.mappers.Mapper;
import com.rbih.loan_evaluation_service.command.model.LoanApplicationDraft;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class LoanApplicationController implements LoanApplicationApi {

	private final LoanApplicationService loanApplicationService;

	private final Mapper mapper;

	@Override
	public ResponseEntity<?> evaluateLoan(LoanApplicationDraft loanApplicationDraft) {
		var application = mapper.from(loanApplicationDraft);
		return switch (loanApplicationService.evaluateThis(application)) {
			case LoanApplicationResult.Rejected rejected ->
				ResponseEntity.unprocessableContent().body(mapper.from(rejected));
			case LoanApplicationResult.Approved approved -> ResponseEntity.ok(mapper.from(approved));
		};
	}

}
