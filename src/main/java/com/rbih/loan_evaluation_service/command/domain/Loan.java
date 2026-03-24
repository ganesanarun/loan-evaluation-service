package com.rbih.loan_evaluation_service.command.domain;

public record Loan(java.math.BigDecimal amount, Purpose purpose, Integer tenureMonths) {
}
