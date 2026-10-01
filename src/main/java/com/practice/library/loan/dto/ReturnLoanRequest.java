package com.practice.library.loan.dto;

import jakarta.validation.constraints.NotNull;

public record ReturnLoanRequest(
		@NotNull
		Long id
) {}