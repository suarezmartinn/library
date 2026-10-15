package com.practice.library.loan.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record CreateLoanRequest(
		@NotNull(message = "Debe especificar el ID del libro a devolver.")
		Long bookId,
		@NotNull(message = "Debe especificar el ID del socio que realiza la devolución.")
		Long memberId,
		@PastOrPresent(message = "La fecha del préstamo no puede ser posterior a hoy.")
		LocalDate loanDate,
		@NotNull(message = "La fecha esperada de devolución no puede estar vacía.")
		LocalDate expectedReturnDate,
		@PastOrPresent(message = "La fecha efectiva de devolución no puede ser posterior a hoy.")
		LocalDate actualReturnDate
) {}