package com.rbih.loan_evaluation_service.command.domain;

public record Applicant(String name, Integer age, Integer creditScore, EmploymentType employmentType,
		java.math.BigDecimal monthlyIncome) {
}
