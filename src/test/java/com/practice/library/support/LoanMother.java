package com.practice.library.support;

import java.time.LocalDate;
import java.util.List;

import com.practice.library.loan.domain.Loan;
import com.practice.library.loan.domain.LoanStatus;
import com.practice.library.loan.dto.CreateLoanRequest;
import com.practice.library.loan.dto.LoanResponse;

public final class LoanMother {

	private LoanMother() {}
	
	public static Loan aLoanWithoutStatusAndDates() {
		return new Loan(10L, MemberMother.anActiveMember(), BookMother.aBook());
	}
	
	public static Loan anOverdueLoan() {
		return new Loan(1L, LocalDate.of(2026, 11, 15), LocalDate.of(2026, 12, 1), LoanStatus.OVERDUE, 
				MemberMother.anActiveMember(), BookMother.aBook());
	}
	
	public static Loan anActiveLoan() {
		return new Loan(2L, LocalDate.now(), LocalDate.now().plusDays(1L), LoanStatus.ACTIVE, 
				MemberMother.anActiveMember(), BookMother.aBook());
	}
	
	public static Loan aReturnedLoan() {
		return new Loan(3L, LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 4), 
				LoanStatus.RETURNED, MemberMother.anActiveMember(), BookMother.aBook());
	}

	public static List<Loan> aLoanList() {
		return List.of(
				anOverdueLoan(),
				anActiveLoan(),
				aReturnedLoan());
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

	public static List<Loan> toMarkAsOverdueLoanList() {
		return List.of(
				new Loan(1L, LocalDate.now().minusDays(20L), LocalDate.now().minusDays(1L),
						LoanStatus.ACTIVE, MemberMother.anActiveMember(), BookMother.aBook()),
				new Loan(2L, LocalDate.now().minusDays(30L), LocalDate.now().minusDays(1L),
						LoanStatus.ACTIVE, MemberMother.anActiveMember(), BookMother.aBook()));
	}
	
	public static List<Loan> anOverdueLoanList() {
		return List.of(
				anOverdueLoan(),
				new Loan(2L, LocalDate.of(2026, 10, 10), LocalDate.of(2026, 11, 25),
						LoanStatus.OVERDUE, MemberMother.anActiveMember(), BookMother.aBook()));
	}

	public static List<LoanResponse> anOverdueLoanResponseList() {
		return List.of(
				new LoanResponse(1L, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15),
						LoanStatus.OVERDUE, 7L, 3L),
				new LoanResponse(2L, LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 19),
						LoanStatus.OVERDUE, 9L, 4L));
	}

	public static List<Loan> aMemberLoanList() {
		return List.of(
				anOverdueLoan(),
				anActiveLoan());
	}
	
	public static List<LoanResponse> aMemberLoanResponseList() {
		return List.of(
				new LoanResponse(1L, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 4),
						LoanStatus.ACTIVE, 7L, 3L),
				new LoanResponse(2L, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 15),
						LoanStatus.RETURNED, 7L, 4L));
	}
}
