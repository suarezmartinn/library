package com.practice.library.common.exception;

public class BusinessRuleException extends CustomException {
	
	public BusinessRuleException(String code, Object[] args) {
		super(code, args);
	}
}
