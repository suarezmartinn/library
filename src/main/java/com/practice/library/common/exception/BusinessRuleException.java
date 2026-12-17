package com.practice.library.common.exception;

import java.util.List;

public class BusinessRuleException extends CustomException {
	
	public BusinessRuleException(String code, List<String> args) {
		super(code, args);
	}
}
