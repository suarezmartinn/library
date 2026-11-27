package com.practice.library.support;

import java.time.LocalDate;
import java.util.List;

import com.practice.library.loan.domain.Loan;
import com.practice.library.loan.domain.LoanStatus;
import com.practice.library.loan.dto.CreateLoanRequest;
import com.practice.library.loan.dto.LoanResponse;

/**
 * Fixtures para tests de Loan. Las fechas son fijas a propósito: ninguna lógica
 * de estos tests depende de "hoy". Request y responses cuentan la misma historia
 * (libro 3, socio 7) para que los tests se lean de corrido.
 */
public final class LoanMother {

	private LoanMother() {}

	// En los tests de controller la entidad es solo una "ficha" que viaja entre mocks.
	public static Loan aLoan() {
		return new Loan();
	}

	public static List<Loan> aLoanList() {
		return List.of(new Loan(), new Loan());
	}

	public static CreateLoanRequest aCreateLoanRequest() {
		return new CreateLoanRequest(3L, 7L, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 4), null);
	}

	public static LoanResponse anActiveLoanResponse() {
		return new LoanResponse(1L, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 4),
				LoanStatus.ACTIVE, 7L, 3L);
	}

	public static LoanResponse aReturnedLoanResponse() {
		return new LoanResponse(1L, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 4),
				LoanStatus.RETURNED, 7L, 3L);
	}

	public static List<LoanResponse> anOverdueLoanResponseList() {
		return List.of(
				new LoanResponse(1L, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15),
						LoanStatus.OVERDUE, 7L, 3L),
				new LoanResponse(2L, LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 19),
						LoanStatus.OVERDUE, 9L, 4L));
	}

	public static List<LoanResponse> aMemberLoanResponseList() {
		return List.of(
				new LoanResponse(1L, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 4),
						LoanStatus.ACTIVE, 7L, 3L),
				new LoanResponse(2L, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 15),
						LoanStatus.RETURNED, 7L, 4L));
	}
}
