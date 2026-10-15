package com.practice.library.loan.dto;

import java.time.LocalDate;

import com.practice.library.loan.domain.LoanStatus;

public record LoanResponse(
	Long id,
	LocalDate loanDate,
	LocalDate expectedReturnDate,
	LocalDate actualReturnDate,
	LoanStatus status,
	Long memberId,
	Long bookId
) {}
