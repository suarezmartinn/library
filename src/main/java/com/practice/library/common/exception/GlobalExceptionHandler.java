package com.practice.library.common.exception;

import java.net.URI;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
	
	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
	
	@Autowired
	private MessageSource messageSource;
	
	@ExceptionHandler(BusinessRuleException.class)
	public ProblemDetail handleBusinessRule(BusinessRuleException ex) {
		
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				messageSource.getMessage(ex.getCode(), ex.getArgs().toArray(), null));
		problemDetail.setTitle(messageSource.getMessage("business.rule.exception.title", null, null));
		problemDetail.setType(URI.create("/errors/business-rule"));
		
		return problemDetail;
	}
	
	@ExceptionHandler(ResourceNotFoundException.class)
	public ProblemDetail handleResourceNotFound(ResourceNotFoundException ex) {
		
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
				messageSource.getMessage(ex.getCode(), ex.getArgs().toArray(), null));
		problemDetail.setTitle(messageSource.getMessage("resource.not.found.exception.title", null, null));
		problemDetail.setType(URI.create("/errors/resource-not-found"));
        
		return problemDetail;
	}
	
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
	        MethodArgumentNotValidException ex,
	        HttpHeaders headers,
	        HttpStatusCode status,
	        WebRequest request) {

	    ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status,
	    		messageSource.getMessage("validation.exception.detail", null, null));

	    problemDetail.setTitle(messageSource.getMessage("validation.exception.title", null, null));

	    var errors = ex.getBindingResult()
	            .getFieldErrors()
	            .stream()
	            .map(error -> Map.of(
	                    "field", error.getField(),
	                    "message", Objects.requireNonNullElse(error.getDefaultMessage(), 
	                    		messageSource.getMessage("validation.exception.default.message", null, null)))).toList();
	    problemDetail.setProperty("errors", errors);
	    problemDetail.setType(URI.create("/errors/not-valid"));

	    return handleExceptionInternal(
	            ex,
	            problemDetail,
	            headers,
	            status,
	            request
	    );
	}
	
	@Override
	protected ResponseEntity<Object> handleHandlerMethodValidationException(
			HandlerMethodValidationException ex,
	        HttpHeaders headers,
	        HttpStatusCode status,
	        WebRequest request) {

	    ProblemDetail problemDetail = ex.getBody();
	    problemDetail.setTitle(messageSource.getMessage("validation.exception.title", null, null));
	    problemDetail.setDetail(messageSource.getMessage("validation.exception.detail", null, null));
	    problemDetail.setType(URI.create("/errors/not-valid"));

	    return handleExceptionInternal(
	            ex,
	            problemDetail,
	            headers,
	            status,
	            request
	    );
	}
	
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
		
		logger.warn(messageSource.getMessage("data.integrity.violation.exception.message", null, null));
		logger.debug(messageSource.getMessage("data.integrity.violation.exception.message", null, null), ex);
		
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, 
				messageSource.getMessage("data.integrity.violation.exception.detail", null, null));
		problemDetail.setTitle(messageSource.getMessage("data.integrity.violation.exception.title", null, null));
		problemDetail.setType(URI.create("/errors/data-integrity"));
		
		return problemDetail;
	}
	
	@ExceptionHandler(Exception.class)
	public ProblemDetail handleUnexpectedException(Exception ex) {
		
		logger.error(messageSource.getMessage("unexpected.exception.message", null, null), ex);
		
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
				messageSource.getMessage("unexpected.exception.detail", null, null));
		problemDetail.setTitle(messageSource.getMessage("unexpected.exception.title", null, null));
		problemDetail.setType(URI.create("/errors/unexpected-error"));
		
		return problemDetail;
	}
}
