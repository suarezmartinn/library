package com.practice.library.common.exception;

import java.util.List;

public class ResourceNotFoundException extends CustomException {
	
	public ResourceNotFoundException(String code, List<String> args) {
		super(code, args);
	}
}
