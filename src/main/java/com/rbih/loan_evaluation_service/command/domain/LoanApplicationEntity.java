package com.rbih.loan_evaluation_service.command.domain;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "loan_application")
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplicationEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private UUID id;

	@Column(nullable = false)
	private ZonedDateTime createdAt;

	@Column(nullable = false)
	private String applicantName;

	@Column(nullable = false)
	private int applicantAge;

	@Column(nullable = false)
	private int creditScore;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EmploymentType employmentType;

	@Column(nullable = false, precision = 15, scale = 2)
	private BigDecimal monthlyIncome;

	@Column(nullable = false, precision = 15, scale = 2)
	private BigDecimal loanAmount;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Purpose loanPurpose;

	@Column(nullable = false)
	private int tenureMonths;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ApplicationStatus status;

}
