package com.rbih.loan_evaluation_service.command.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

@Component
public class EmiCalculator {

	private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);

	private static final int MONEY_SCALE = 2;

	private static final BigDecimal MONTHLY_RATE_DIVISOR = BigDecimal.valueOf(1200);

	/*
	 * EMI = P * r * (1+r)^n / ((1+r)^n - 1)
	 */
	public EmiPayables calculate(BigDecimal principal, int tenureMonths, BigDecimal annualRate) {
		var monthlyRate = annualRate.divide(MONTHLY_RATE_DIVISOR, MC);
		var onePlusRPowerN = BigDecimal.ONE.add(monthlyRate).pow(tenureMonths, MC);
		var numerator = principal.multiply(monthlyRate, MC).multiply(onePlusRPowerN, MC);
		var denominator = onePlusRPowerN.subtract(BigDecimal.ONE);
		var emi = numerator.divide(denominator, MONEY_SCALE, RoundingMode.HALF_UP);
		var totalPayable = emi.multiply(BigDecimal.valueOf(tenureMonths)).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
		return new EmiPayables(emi, totalPayable);
	}

}
