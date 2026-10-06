package com.practice.library.common.dto;

import java.time.LocalDateTime;

public record CustomErrorResponse(
	LocalDateTime timestamp,
	int status,
	String message,
	String path
) {}
