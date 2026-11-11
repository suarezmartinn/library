package com.practice.library.common.exception;

public class CustomException extends RuntimeException {

	private String code;
	private Object[] args;
	
	public CustomException(String code, Object[] args) {
		this.code = code;
		this.args = args;
		super("");
	}
	
	public String getCode() {
		return this.code;
	}
	public Object[] getArgs() {
		return this.args;
	}
}
