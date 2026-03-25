package com.rbih.loan_evaluation_service.command.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

@Component
public class EmiCalculator {

	private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);

	private static final BigDecimal MONTHLY_RATE_DIVISOR = BigDecimal.valueOf(1200);

	/*
	 * EMI = P * r * (1+r)^n / ((1+r)^n - 1)
	 */
	public EmiPayables calculate(Money principal, int tenureMonths, BigDecimal annualRate) {
		var p = principal.amount();
		var monthlyRate = annualRate.divide(MONTHLY_RATE_DIVISOR, MC);
		var onePlusRPowerN = BigDecimal.ONE.add(monthlyRate).pow(tenureMonths, MC);
		var numerator = p.multiply(monthlyRate, MC).multiply(onePlusRPowerN, MC);
		var denominator = onePlusRPowerN.subtract(BigDecimal.ONE);
		var emi = Money.of(numerator.divide(denominator, MC));
		var totalPayable = emi.multiply(tenureMonths);
		return new EmiPayables(emi, totalPayable);
	}

}
