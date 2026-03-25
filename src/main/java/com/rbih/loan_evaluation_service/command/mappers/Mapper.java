package com.rbih.loan_evaluation_service.command.mappers;

import java.util.List;

import com.rbih.loan_evaluation_service.command.domain.Applicant;
import com.rbih.loan_evaluation_service.command.domain.EmploymentType;
import com.rbih.loan_evaluation_service.command.domain.Loan;
import com.rbih.loan_evaluation_service.command.domain.LoanApplication;
import com.rbih.loan_evaluation_service.command.domain.LoanApplicationResult;
import com.rbih.loan_evaluation_service.command.domain.Money;
import com.rbih.loan_evaluation_service.command.domain.Offer;
import com.rbih.loan_evaluation_service.command.domain.Purpose;
import com.rbih.loan_evaluation_service.command.model.ApplicantDraft;
import com.rbih.loan_evaluation_service.command.model.LoanApplicationDraft;
import com.rbih.loan_evaluation_service.command.model.LoanApprovedRepresentation;
import com.rbih.loan_evaluation_service.command.model.LoanDraft;
import com.rbih.loan_evaluation_service.command.model.LoanOffer;
import com.rbih.loan_evaluation_service.command.model.LoanRejectedRepresentation;
import com.rbih.loan_evaluation_service.command.model.RejectionReason;
import com.rbih.loan_evaluation_service.command.model.RiskBand;
import org.springframework.stereotype.Component;

@Component
public class Mapper {

	public LoanApplication from(LoanApplicationDraft draft) {
		return new LoanApplication(from(draft.getApplicant()), from(draft.getLoan()));
	}

	public LoanRejectedRepresentation from(LoanApplicationResult.Rejected rejected) {
		return new LoanRejectedRepresentation(rejected.applicationId(), LoanRejectedRepresentation.StatusEnum.REJECTED,
				from(rejected.rejectionReasons()));
	}

	private List<RejectionReason> from(List<com.rbih.loan_evaluation_service.command.domain.RejectionReason> reasons) {
		return reasons.stream().map(this::from).toList();
	}

	private RejectionReason from(com.rbih.loan_evaluation_service.command.domain.RejectionReason reason) {
		return switch (reason) {
			case LOW_CREDIT_SCORE -> RejectionReason.LOW_CREDIT_SCORE;
			case AGE_TENURE_LIMIT_EXCEEDED -> RejectionReason.AGE_TENURE_LIMIT_EXCEEDED;
			case EMI_EXCEEDS_60_PERCENT -> RejectionReason.EMI_EXCEEDS_60_PERCENT;
		};
	}

	private Applicant from(ApplicantDraft draft) {
		return new Applicant(draft.getName(), draft.getAge(), draft.getCreditScore(), from(draft.getEmploymentType()),
				Money.of(draft.getMonthlyIncome()));
	}

	private EmploymentType from(com.rbih.loan_evaluation_service.command.model.EmploymentType type) {
		return switch (type) {
			case SALARIED -> EmploymentType.SALARIED;
			case SELF_EMPLOYED -> EmploymentType.SELF_EMPLOYED;
		};
	}

	private Loan from(LoanDraft draft) {
		return new Loan(Money.of(draft.getAmount()), from(draft.getPurpose()), draft.getTenureMonths());
	}

	private Purpose from(com.rbih.loan_evaluation_service.command.model.LoanPurpose purpose) {
		return switch (purpose) {
			case HOME -> Purpose.HOME;
			case PERSONAL -> Purpose.PERSONAL;
			case AUTO -> Purpose.AUTO;
		};
	}

	public LoanApprovedRepresentation from(LoanApplicationResult.Approved approved) {
		return new LoanApprovedRepresentation().applicationId(approved.applicationId())
			.status(LoanApprovedRepresentation.StatusEnum.APPROVED)
			.riskBand(from(approved.riskBand()))
			.offer(from(approved.offer()));
	}

	private LoanOffer from(Offer offer) {
		return new LoanOffer(offer.interestRate(), offer.tenureMonths(), offer.emi().amount(),
				offer.totalPayable().amount());
	}

	private RiskBand from(com.rbih.loan_evaluation_service.command.domain.RiskBand riskBand) {
		return switch (riskBand) {
			case LOW -> RiskBand.LOW;
			case MEDIUM -> RiskBand.MEDIUM;
			case HIGH -> RiskBand.HIGH;
		};
	}

}
