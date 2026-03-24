package com.rbih.loan_evaluation_service.command;

import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.StreamSupport;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.rbih.loan_evaluation_service.matchers.AnyUUIDMatcher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;
import static net.javacrumbs.jsonunit.core.Option.IGNORING_ARRAY_ORDER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoanApplicationControllerTest {

	@Autowired
	private MockMvc mockMvc;

	private final ObjectMapper objectMapper = new ObjectMapper();

	// utility
	private JsonNode sortErrorsByField(JsonNode node) {
		var copy = node.deepCopy();
		var errors = (ArrayNode) copy.get("errors");

		List<JsonNode> sorted = StreamSupport.stream(errors.spliterator(), false)
			.sorted(Comparator.comparing(e -> e.path("field").asText()))
			.toList();

		errors.removeAll();
		sorted.forEach(errors::add);
		return copy;
	}

	@Nested
	@DisplayName("Validation errors of POST /applications")
	class ValidationErrors {

		@Test
		void shouldReturnAllValidationErrorsInOneResponse() throws Exception {
			String payload = """
					{
					  "applicant": {
					    "name": "",
					    "age": 18,
					    "monthlyIncome": null,
					    "employmentType": "SALARIED",
					    "creditScore": 200
					  },
					  "loan": {
					    "amount": 5000,
					    "tenureMonths": 3,
					    "purpose": "PERSONAL"
					  }
					}
					""";
			var expectedResponse = """
					{
					  "error": "Bad Request",
					  "errors": [
					    {
					      "field": "applicant.age",
					      "message": "must be greater than or equal to 21"
					    },
					    {
					      "field": "applicant.creditScore",
					      "message": "must be greater than or equal to 300"
					    },
					    {
					    "field": "applicant.monthlyIncome",
					    "message": "must not be null"
					    },
					    {
					      "field": "applicant.name",
					      "message": "size must be between 1 and 100"
					    },
					    {
					      "field": "loan.amount",
					      "message": "must be greater than or equal to 10000"
					    },
					    {
					      "field": "loan.tenureMonths",
					      "message": "must be greater than or equal to 6"
					    }
					  ],
					  "message": "Validation failed: 6 errors",
					  "status": 400
					}
					""";
			JsonNode expectedErrorResponse = objectMapper.readTree(expectedResponse);

			MvcResult result = mockMvc
				.perform(post("/applications").contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(status -> assertThat(status.getResponse().getStatus())
					.isEqualTo(HttpStatus.BAD_REQUEST.value()))
				.andReturn();
			JsonNode actualResponse = objectMapper.readTree(result.getResponse().getContentAsString());

			assertThat(sortErrorsByField(actualResponse)).isEqualTo(expectedErrorResponse);
		}

	}

	@Nested
	@DisplayName("Rejection of POST /applications")
	class RejectionErrors {

		@Test
		void rejectWhenCreditScoreIsLesserThan600() throws Exception {
			var lowerCreditScore = new Random().nextInt(300, 600);
			var payload = """
					{
					   "applicant": {
					     "name": "John Doe",
					     "age": 30,
					     "monthlyIncome": 75000,
					     "employmentType": "SALARIED",
					     "creditScore": %d
					   },
					   "loan": {
					     "amount": 500000,
					     "tenureMonths": 36,
					     "purpose": "PERSONAL"
					   }
					 }
					""".formatted(lowerCreditScore);
			var expectedResponse = """
					{
					  "applicationId": "${json-unit.matches:any-uuid}",
					          "status": "REJECTED",
					          "rejectionReasons": [
					              "LOW_CREDIT_SCORE"
					          ]
					}
					""";
			var expectedSuccessResponse = objectMapper.readTree(expectedResponse);

			var result = mockMvc.perform(post("/applications").contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(status().isUnprocessableContent())
				.andReturn();
			var actualResponse = objectMapper.readTree(result.getResponse().getContentAsString());

			assertThatJson(actualResponse).withMatcher("any-uuid", new AnyUUIDMatcher())
				.isEqualTo(expectedSuccessResponse);
		}

		@Test
		void rejectWhenTenurePlusAgeIsGreaterThan65() throws Exception {
			var age = new Random().nextInt(41, 60);
			var tenureInMonths = new Random().nextInt(320, 360);
			var payload = """
					{
					   "applicant": {
					     "name": "John Doe",
					     "age": %d,
					     "monthlyIncome": 75000,
					     "employmentType": "SALARIED",
					     "creditScore": 700
					   },
					   "loan": {
					     "amount": 500000,
					     "tenureMonths": %d,
					     "purpose": "PERSONAL"
					   }
					 }
					""".formatted(age, tenureInMonths);
			var expectedResponse = """
					{
					  "applicationId": "${json-unit.matches:any-uuid}",
					        "status": "REJECTED",
					        "rejectionReasons": [
					            "AGE_TENURE_LIMIT_EXCEEDED"
					        ]
					}
					""";
			var expectedSuccessResponse = objectMapper.readTree(expectedResponse);

			var result = mockMvc.perform(post("/applications").contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(status().isUnprocessableContent())
				.andReturn();
			var actualResponse = objectMapper.readTree(result.getResponse().getContentAsString());

			assertThatJson(actualResponse).withMatcher("any-uuid", new AnyUUIDMatcher())
				.isEqualTo(expectedSuccessResponse);
		}

		@Test
		void rejectWhenEmiIsGreaterThan60PercentageOfMonthlySalary() throws Exception {
			var payload = """
					{
					   "applicant": {
					     "name": "John Doe",
					     "age": 30,
					     "monthlyIncome": 25000,
					     "employmentType": "SALARIED",
					     "creditScore": 770
					   },
					   "loan": {
					     "amount": 500000,
					     "tenureMonths": 36,
					     "purpose": "PERSONAL"
					   }
					 }
					""";
			var expectedResponse = """
					{
					  "applicationId": "${json-unit.matches:any-uuid}",
					   "status": "REJECTED",
					   "rejectionReasons": [
					      "EMI_EXCEEDS_60_PERCENT"
					   ]
					}
					""";
			var expectedRejectedResponse = objectMapper.readTree(expectedResponse);

			var result = mockMvc.perform(post("/applications").contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(status().isUnprocessableContent())
				.andReturn();
			var actualResponse = objectMapper.readTree(result.getResponse().getContentAsString());

			assertThatJson(actualResponse).withMatcher("any-uuid", new AnyUUIDMatcher())
				.isEqualTo(expectedRejectedResponse);
		}

		@Test
		void rejectWhenTenureAndEmiDoNotMeetEligibilityCriteria() throws Exception {
			var expectedResponse = """
					{
					  "applicationId": "${json-unit.matches:any-uuid}",
					   "status": "REJECTED",
					   "rejectionReasons": [
					      "AGE_TENURE_LIMIT_EXCEEDED",
					      "EMI_EXCEEDS_60_PERCENT"
					   ]
					}
					""";
			var payload = """
					{
					   "applicant": {
					     "name": "John Doe",
					     "age": 55,
					     "monthlyIncome": 250,
					     "employmentType": "SALARIED",
					     "creditScore": 770
					   },
					   "loan": {
					     "amount": 500000,
					     "tenureMonths": 300,
					     "purpose": "PERSONAL"
					   }
					 }
					""";
			var expectedRejectedResponse = objectMapper.readTree(expectedResponse);

			var result = mockMvc.perform(post("/applications").contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(status().isUnprocessableContent())
				.andReturn();
			var actualResponse = objectMapper.readTree(result.getResponse().getContentAsString());

			assertThatJson(actualResponse).withMatcher("any-uuid", new AnyUUIDMatcher())
				.when(IGNORING_ARRAY_ORDER)
				.isEqualTo(expectedRejectedResponse);
		}

	}

	@Nested
	@DisplayName("Accepted POST /applications")
	class SuccessfulAcceptedLoanApplications {

		@Test
		void returnSuccessfulResponseForLowRiskBand() throws Exception {
			var lowRiskCreditScore = new Random().nextInt(750, 901);
			var payload = """
					{
					   "applicant": {
					     "name": "John Doe",
					     "age": 30,
					     "monthlyIncome": 75000,
					     "employmentType": "SALARIED",
					     "creditScore": %d
					   },
					   "loan": {
					     "amount": 500000,
					     "tenureMonths": 36,
					     "purpose": "PERSONAL"
					   }
					 }
					""".formatted(lowRiskCreditScore);
			var expectedResponse = """
					{
					  "applicationId": "${json-unit.matches:any-uuid}",
					  "status": "APPROVED",
					  "riskBand": "LOW",
					  "offer": {
					    "interestRate": 12.0,
					    "tenureMonths": 36,
					    "emi": 16607.15,
					    "totalPayable": 597857.4
					  }
					}
					""";
			var expectedSuccessResponse = objectMapper.readTree(expectedResponse);

			var result = mockMvc.perform(post("/applications").contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(status().isOk())
				.andReturn();
			var actualResponse = objectMapper.readTree(result.getResponse().getContentAsString());

			assertThatJson(actualResponse).withMatcher("any-uuid", new AnyUUIDMatcher())
				.isEqualTo(expectedSuccessResponse);
		}

		@Test
		void returnSuccessfulWithMediumRiskPremium() throws Exception {
			var mediumCreditScore = new Random().nextInt(650, 750);
			var payload = """
					{
					   "applicant": {
					     "name": "John Doe",
					     "age": 30,
					     "monthlyIncome": 75000,
					     "employmentType": "SALARIED",
					     "creditScore": %d
					   },
					   "loan": {
					     "amount": 500000,
					     "tenureMonths": 36,
					     "purpose": "PERSONAL"
					   }
					 }
					""".formatted(mediumCreditScore);
			var expectedResponse = """
					{
					  "applicationId": "${json-unit.matches:any-uuid}",
					  "status": "APPROVED",
					  "riskBand": "MEDIUM",
					  "offer": {
					    "interestRate": 13.5,
					    "tenureMonths": 36,
					    "emi": 16967.64,
					    "totalPayable": 610835.04
					  }
					}
					""";
			var expectedSuccessResponse = objectMapper.readTree(expectedResponse);

			var result = mockMvc.perform(post("/applications").contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(status().isOk())
				.andReturn();
			var actualResponse = objectMapper.readTree(result.getResponse().getContentAsString());

			assertThatJson(actualResponse).withMatcher("any-uuid", new AnyUUIDMatcher())
				.isEqualTo(expectedSuccessResponse);
		}

		@Test
		void returnSuccessfulWithHighRiskPremium() throws Exception {
			var highCreditScore = new Random().nextInt(600, 650);
			var payload = """
					{
					   "applicant": {
					     "name": "John Doe",
					     "age": 30,
					     "monthlyIncome": 75000,
					     "employmentType": "SALARIED",
					     "creditScore": %s
					   },
					   "loan": {
					     "amount": 500000,
					     "tenureMonths": 36,
					     "purpose": "PERSONAL"
					   }
					 }
					""".formatted(highCreditScore);
			var expectedResponse = """
					{
					  "applicationId": "${json-unit.matches:any-uuid}",
					  "status": "APPROVED",
					  "riskBand": "HIGH",
					  "offer": {
					    "interestRate": 15.0,
					    "tenureMonths": 36,
					    "emi": 17332.66,
					    "totalPayable": 623975.76
					  }
					}
					""";
			var expectedSuccessResponse = objectMapper.readTree(expectedResponse);

			var result = mockMvc.perform(post("/applications").contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(status().isOk())
				.andReturn();
			var actualResponse = objectMapper.readTree(result.getResponse().getContentAsString());

			assertThatJson(actualResponse).withMatcher("any-uuid", new AnyUUIDMatcher())
				.isEqualTo(expectedSuccessResponse);
		}

		@Test
		void returnSuccessfulWithEmploymentPremium() throws Exception {
			var lowRiskCreditScore = new Random().nextInt(750, 901);
			var payload = """
					{
					   "applicant": {
					     "name": "John Doe",
					     "age": 30,
					     "monthlyIncome": 75000,
					     "employmentType": "SELF_EMPLOYED",
					     "creditScore": %d
					   },
					   "loan": {
					     "amount": 500000,
					     "tenureMonths": 36,
					     "purpose": "PERSONAL"
					   }
					 }
					""".formatted(lowRiskCreditScore);
			var expectedResponse = """
					{
					  "applicationId": "${json-unit.matches:any-uuid}",
					  "status": "APPROVED",
					  "riskBand": "LOW",
					  "offer": {
					    "interestRate": 13.0,
					    "tenureMonths": 36,
					    "emi": 16846.98,
					    "totalPayable": 606491.28
					  }
					}
					""";
			var expectedSuccessResponse = objectMapper.readTree(expectedResponse);

			var result = mockMvc.perform(post("/applications").contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(status().isOk())
				.andReturn();
			var actualResponse = objectMapper.readTree(result.getResponse().getContentAsString());

			assertThatJson(actualResponse).withMatcher("any-uuid", new AnyUUIDMatcher())
				.isEqualTo(expectedSuccessResponse);
		}

		@Test
		void returnSuccessfulResponseWithLoanSizePremium() throws Exception {
			var lowRiskCreditScore = new Random().nextInt(750, 901);
			var payload = """
					{
					   "applicant": {
					     "name": "John Doe",
					     "age": 30,
					     "monthlyIncome": 75000,
					     "employmentType": "SALARIED",
					     "creditScore": %d
					   },
					   "loan": {
					     "amount": 1000001,
					     "tenureMonths": 36,
					     "purpose": "PERSONAL"
					   }
					 }
					""".formatted(lowRiskCreditScore);
			var expectedResponse = """
					{
					  "applicationId": "${json-unit.matches:any-uuid}",
					  "status": "APPROVED",
					  "riskBand": "LOW",
					  "offer": {
					    "interestRate": 12.5,
					    "tenureMonths": 36,
					    "emi": 33453.66,
					    "totalPayable": 1204331.76
					  }
					}
					""";
			var expectedSuccessResponse = objectMapper.readTree(expectedResponse);

			var result = mockMvc.perform(post("/applications").contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(status().isOk())
				.andReturn();
			var actualResponse = objectMapper.readTree(result.getResponse().getContentAsString());

			assertThatJson(actualResponse).withMatcher("any-uuid", new AnyUUIDMatcher())
				.isEqualTo(expectedSuccessResponse);
		}

		@Test
		void returnSuccessfulResponseWithLoanSizeEmploymentAndRiskPremium() throws Exception {
			var mediumHighScore = new Random().nextInt(650, 750);
			var payload = """
					{
					   "applicant": {
					     "name": "John Doe",
					     "age": 30,
					     "monthlyIncome": 75000,
					     "employmentType": "SELF_EMPLOYED",
					     "creditScore": %d
					   },
					   "loan": {
					     "amount": 1000001,
					     "tenureMonths": 36,
					     "purpose": "PERSONAL"
					   }
					 }
					""".formatted(mediumHighScore);
			var expectedResponse = """
					{
					  "applicationId": "${json-unit.matches:any-uuid}",
					  "status": "APPROVED",
					  "riskBand": "MEDIUM",
					  "offer": {
					    "interestRate": 15.0,
					    "tenureMonths": 36,
					    "emi": 34665.36,
					    "totalPayable": 1247952.96
					  }
					}
					""";
			var expectedSuccessResponse = objectMapper.readTree(expectedResponse);

			var result = mockMvc.perform(post("/applications").contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(status().isOk())
				.andReturn();
			var actualResponse = objectMapper.readTree(result.getResponse().getContentAsString());

			assertThatJson(actualResponse).withMatcher("any-uuid", new AnyUUIDMatcher())
				.isEqualTo(expectedSuccessResponse);
		}

	}

}
