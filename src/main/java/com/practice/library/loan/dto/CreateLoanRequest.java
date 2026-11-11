package com.practice.library.loan.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record CreateLoanRequest(
		@NotNull(message = "{loan.missing.book.id}")
		Long bookId,
		@NotNull(message = "{loan.missing.member.id}")
		Long memberId,
		@PastOrPresent(message = "")
		LocalDate loanDate,
		@NotNull(message = "{loan.missing.expectedreturndate}")
		LocalDate expectedReturnDate,
		@PastOrPresent(message = "{loan.wrong.actualreturndate}")
		LocalDate actualReturnDate
) {}