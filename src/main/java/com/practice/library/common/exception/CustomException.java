package com.practice.library.common.exception;

import java.util.List;

public class CustomException extends RuntimeException {

	private String code;
	private List<Object> args;
	
	public CustomException(String code, List<Object> args) {
		this.code = code;
		this.args = args;
		super("");
	}
	
	public String getCode() {
		return this.code;
	}
	public List<Object> getArgs() {
		return this.args;
	}
}
