package com.practice.library.common.exception;

public class ResourceNotFoundException extends CustomException {
	
	public ResourceNotFoundException(String code, Object[] args) {
		super(code, args);
	}
}
