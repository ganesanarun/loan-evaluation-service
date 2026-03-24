package com.rbih.loan_evaluation_service.command.domain;

import java.math.BigDecimal;

public record Offer(BigDecimal interestRate, int tenureMonths, BigDecimal emi, BigDecimal totalPayable) {
}
