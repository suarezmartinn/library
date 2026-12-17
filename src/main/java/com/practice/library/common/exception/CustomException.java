package com.practice.library.common.exception;

import java.util.List;

public class CustomException extends RuntimeException {

	private String code;
	private List<String> args;
	
	public CustomException(String code, List<String> args) {
		this.code = code;
		this.args = args;
		super("");
	}
	
	public String getCode() {
		return this.code;
	}
	public List<String> getArgs() {
		return this.args;
	}
}
