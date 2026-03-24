package com.rbih.loan_evaluation_service.command.domain;

import java.util.List;
import java.util.UUID;

public sealed interface LoanApplicationResult {

	record Rejected(UUID applicationId, List<RejectionReason> rejectionReasons) implements LoanApplicationResult {
	}

}
