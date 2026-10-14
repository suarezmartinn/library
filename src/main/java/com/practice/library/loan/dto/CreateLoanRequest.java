package com.practice.library.loan.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record CreateLoanRequest(
		@NotNull Long bookId,
		@NotNull Long memberId,
		@PastOrPresent LocalDate loanDate,
		@NotNull LocalDate expectedReturnDate,
		@PastOrPresent LocalDate actualReturnDate
) {}