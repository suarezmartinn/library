package com.practice.library.loan.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record CreateLoanRequest(
		@NotNull
		Long bookId,
		@NotNull
		Long memberId,
		@PastOrPresent
		LocalDate loanDate,
		@NotBlank
		LocalDate expectedReturnDate
) {}