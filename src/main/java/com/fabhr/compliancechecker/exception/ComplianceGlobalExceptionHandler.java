package com.fabhr.compliancechecker.exception;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.fabhr.compliancechecker")
public class ComplianceGlobalExceptionHandler {

	@ExceptionHandler(ComplianceValidationException.class)
	public ResponseEntity<Map<String, Object>> handleComplianceValidation(ComplianceValidationException ex) {
		Map<String, Object> body = new HashMap<>();
		body.put("error", ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
	}

	@ExceptionHandler(PayrollBusinessException.class)
	public ResponseEntity<Map<String, Object>> handlePayrollBusiness(PayrollBusinessException ex) {
		Map<String, Object> body = new HashMap<>();
		body.put("error", ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
		String message = ex.getBindingResult().getFieldErrors().stream()
				.map(this::formatFieldError)
				.collect(Collectors.joining("; "));
		Map<String, Object> body = new HashMap<>();
		body.put("error", message.isEmpty() ? "Validation failed" : message);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
	}

	private String formatFieldError(FieldError fe) {
		return fe.getField() + ": " + fe.getDefaultMessage();
	}
}
