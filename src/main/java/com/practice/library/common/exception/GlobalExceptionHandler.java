package com.practice.library.common.exception;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.practice.library.common.dto.CustomErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(BusinessRuleException.class)
	public ResponseEntity<CustomErrorResponse> handleBusinessRule(BusinessRuleException ex, WebRequest request) {
		CustomErrorResponse body = new CustomErrorResponse(
	            LocalDateTime.now(),
	            HttpStatus.BAD_REQUEST.value(),
	            ex.getMessage(),
	            request.getDescription(false)
	        );
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
	}
	
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<CustomErrorResponse> handleResourceNotFound(ResourceNotFoundException ex, WebRequest request) {
		CustomErrorResponse body = new CustomErrorResponse(
	            LocalDateTime.now(),
	            HttpStatus.NOT_FOUND.value(),
	            ex.getMessage(),
	            request.getDescription(false)
	        );
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<CustomErrorResponse> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
		String message = ex.getBindingResult().getFieldErrors().stream()
	            .map(error -> error.getField() + ": " + error.getDefaultMessage())
	            .collect(Collectors.joining(" | "));

	        CustomErrorResponse body = new CustomErrorResponse(
	            LocalDateTime.now(),
	            HttpStatus.BAD_REQUEST.value(),
	            message,
	            request.getDescription(false)
	        );
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
	}
	
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<CustomErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex, WebRequest request) {
		CustomErrorResponse body = new CustomErrorResponse (
				LocalDateTime.now(),
				HttpStatus.CONFLICT.value(),
				ex.getMessage(),
				request.getDescription(false)
		);
		
		return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
	}
}
