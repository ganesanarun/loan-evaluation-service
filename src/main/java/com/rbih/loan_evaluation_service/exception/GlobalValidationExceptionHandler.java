package com.rbih.loan_evaluation_service.exception;

import java.util.List;

import com.rbih.loan_evaluation_service.command.model.ValidationErrorRepresentation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalValidationExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ValidationErrorRepresentation> handleValidationErrors(
			MethodArgumentNotValidException exception) {
		List<com.rbih.loan_evaluation_service.command.model.FieldError> errors = exception.getBindingResult()
			.getAllErrors()
			.stream()
			.map(this::toContractFieldError)
			.toList();

		ValidationErrorRepresentation body = new ValidationErrorRepresentation().status(HttpStatus.BAD_REQUEST.value())
			.error(HttpStatus.BAD_REQUEST.getReasonPhrase())
			.message("Validation failed: " + errors.size() + " errors")
			.errors(errors);

		return ResponseEntity.badRequest().body(body);
	}

	private com.rbih.loan_evaluation_service.command.model.FieldError toContractFieldError(ObjectError error) {
		String field = error instanceof FieldError fieldError ? fieldError.getField() : error.getObjectName();
		String message = error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage();
		return new com.rbih.loan_evaluation_service.command.model.FieldError().field(field).message(message);
	}

}
