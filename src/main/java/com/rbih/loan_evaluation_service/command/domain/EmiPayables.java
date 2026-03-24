package com.rbih.loan_evaluation_service.command.domain;

import java.math.BigDecimal;

public record EmiPayables(BigDecimal emi, BigDecimal totalPayable) {
}
