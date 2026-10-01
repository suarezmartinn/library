package com.practice.library.loan.dto;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.practice.library.loan.domain.Loan;

@Component
public class LoanMapper {
	public Loan toEntity(CreateLoanRequest request) {
		Loan loan = new Loan();
		loan.setLoanDate(request.loanDate() != null ? request.loanDate() : LocalDate.now());
		loan.setExpectedReturnDate(request.expectedReturnDate());
		
		return loan;
	}
	
	public LoanResponse toResponse(Loan loan) {
		return new LoanResponse(loan.getId(), loan.getLoanDate(), loan.getExpectedReturnDate(), loan.getStatus(), loan.getMember().getId(), loan.getBook().getId());
	}
}
