package com.rbih.loan_evaluation_service.command.domain;

public record LoanApplication(Applicant applicant, Loan loan) {

	public LoanApplicationEntity toEntity() {
		return LoanApplicationEntity.builder()
			.applicantAge(applicant.age())
			.applicantName(applicant.name())
			.monthlyIncome(applicant.monthlyIncome())
			.creditScore(applicant.creditScore())
			.employmentType(applicant.employmentType())
			.loanAmount(loan.amount())
			.loanPurpose(loan.purpose())
			.tenureMonths(loan.tenureMonths())
			.build();
	}

}
